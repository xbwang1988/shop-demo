package com.shop.demo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.demo.common.constant.OrderStatus;
import com.shop.demo.common.exception.BusinessException;
import com.shop.demo.dto.OrderCreateDTO;
import com.shop.demo.entity.*;
import com.shop.demo.mapper.OrderItemMapper;
import com.shop.demo.mapper.OrderMapper;
import com.shop.demo.mapper.ProductSkuMapper;
import com.shop.demo.service.CartService;
import com.shop.demo.service.OrderService;
import com.shop.demo.service.UserAddressService;
import com.shop.demo.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;
    private final CartService cartService;
    private final UserAddressService userAddressService;
    private final ProductSkuMapper productSkuMapper;

    @Override
    public OrderConfirmVO confirmOrder(Long userId) {
        List<CartItemVO> cartItems = cartService.listCart(userId);
        List<CartItemVO> checkedItems = cartItems.stream()
                .filter(CartItemVO::getChecked)
                .collect(Collectors.toList());

        if (checkedItems.isEmpty()) {
            throw new BusinessException("请选择要结算的商品");
        }

        List<UserAddress> addresses = userAddressService.listByUserId(userId);

        BigDecimal totalAmount = checkedItems.stream()
                .map(CartItemVO::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal freightAmount = BigDecimal.ZERO; // 免运费
        BigDecimal payAmount = totalAmount.add(freightAmount);

        OrderConfirmVO vo = new OrderConfirmVO();
        vo.setCartItems(checkedItems);
        vo.setAddresses(addresses);
        vo.setTotalAmount(totalAmount);
        vo.setFreightAmount(freightAmount);
        vo.setPayAmount(payAmount);
        return vo;
    }

    @Override
    @Transactional
    public String createOrder(Long userId, OrderCreateDTO dto) {
        // 获取选中的购物车商品
        List<CartItemVO> cartItems = cartService.listCart(userId);
        List<CartItemVO> checkedItems = cartItems.stream()
                .filter(CartItemVO::getChecked)
                .collect(Collectors.toList());

        if (checkedItems.isEmpty()) {
            throw new BusinessException("请选择要结算的商品");
        }

        // 获取收货地址
        UserAddress address = userAddressService.getById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        // 生成订单号
        String orderNo = IdUtil.getSnowflakeNextIdStr();

        // 计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItemVO cartItem : checkedItems) {
            // 检查库存
            ProductSku sku = productSkuMapper.selectById(cartItem.getSkuId());
            if (sku == null || sku.getStock() < cartItem.getQuantity()) {
                throw new BusinessException("商品 " + cartItem.getProductName() + " 库存不足");
            }

            // 扣减库存
            sku.setStock(sku.getStock() - cartItem.getQuantity());
            productSkuMapper.updateById(sku);

            // 创建订单项
            OrderItem item = new OrderItem();
            item.setOrderNo(orderNo);
            item.setProductId(cartItem.getProductId());
            item.setSkuId(cartItem.getSkuId());
            item.setProductName(cartItem.getProductName());
            item.setSkuAttrs(cartItem.getSkuAttrs());
            item.setProductImage(cartItem.getProductImage());
            item.setPrice(cartItem.getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setTotalPrice(cartItem.getTotalPrice());
            orderItems.add(item);

            totalAmount = totalAmount.add(cartItem.getTotalPrice());
        }

        // 创建订单
        BigDecimal freightAmount = BigDecimal.ZERO;
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(freightAmount);
        order.setPayAmount(totalAmount.add(freightAmount));
        order.setStatus(OrderStatus.UNPAID.getCode());
        order.setPaymentType(dto.getPaymentType());
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetailAddress());
        order.setRemark(dto.getRemark());
        order.setDeleted(0);
        save(order);

        // 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 清除购物车中已下单商品
        for (CartItemVO cartItem : checkedItems) {
            cartService.deleteCart(userId, cartItem.getSkuId());
        }

        return orderNo;
    }

    @Override
    public IPage<OrderVO> listOrders(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);

        IPage<Order> orderPage = page(page, wrapper);
        return orderPage.convert(this::toOrderVO);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, String orderNo) {
        Order order = getOrderByNo(userId, orderNo);
        return toOrderVO(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, String orderNo) {
        Order order = getOrderByNo(userId, orderNo);
        if (order.getStatus() != OrderStatus.UNPAID.getCode()) {
            throw new BusinessException("只有待付款订单可以取消");
        }

        // 恢复库存
        restoreStock(order.getId());

        order.setStatus(OrderStatus.CANCELLED.getCode());
        updateById(order);
    }

    @Override
    @Transactional
    public void payOrder(Long userId, String orderNo, Integer paymentType) {
        Order order = getOrderByNo(userId, orderNo);
        if (order.getStatus() != OrderStatus.UNPAID.getCode()) {
            throw new BusinessException("订单状态异常");
        }

        order.setStatus(OrderStatus.PAID.getCode());
        order.setPaymentType(paymentType);
        order.setPaymentTime(LocalDateTime.now());
        updateById(order);
    }

    @Override
    public void receiveOrder(Long userId, String orderNo) {
        Order order = getOrderByNo(userId, orderNo);
        if (order.getStatus() != OrderStatus.DELIVERED.getCode()) {
            throw new BusinessException("订单状态异常");
        }

        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setReceiveTime(LocalDateTime.now());
        updateById(order);
    }

    private Order getOrderByNo(Long userId, String orderNo) {
        Order order = getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private void restoreStock(Long orderId) {
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            if (sku != null) {
                sku.setStock(sku.getStock() + item.getQuantity());
                productSkuMapper.updateById(sku);
            }
        }
    }

    private OrderVO toOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtil.copyProperties(order, vo);
        vo.setStatusDesc(OrderStatus.fromCode(order.getStatus()).getDesc());

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        List<OrderItemVO> itemVOs = items.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtil.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }
}
