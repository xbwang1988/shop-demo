package com.shop.demo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.demo.common.constant.OrderStatus;
import com.shop.demo.common.exception.BusinessException;
import com.shop.demo.dto.CategoryDTO;
import com.shop.demo.dto.ProductDTO;
import com.shop.demo.entity.*;
import com.shop.demo.mapper.*;
import com.shop.demo.service.AdminService;
import com.shop.demo.vo.DashboardVO;
import com.shop.demo.vo.OrderItemVO;
import com.shop.demo.vo.OrderVO;
import com.shop.demo.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void addProduct(ProductDTO dto) {
        Product product = new Product();
        BeanUtil.copyProperties(dto, product);
        product.setStatus(1);
        product.setSales(0);
        product.setDeleted(0);
        productMapper.insert(product);

        if (CollUtil.isNotEmpty(dto.getSkuList())) {
            for (ProductDTO.SkuDTO skuDTO : dto.getSkuList()) {
                ProductSku sku = new ProductSku();
                BeanUtil.copyProperties(skuDTO, sku);
                sku.setProductId(product.getId());
                sku.setDeleted(0);
                productSkuMapper.insert(sku);
            }
        }
    }

    @Override
    @Transactional
    public void updateProduct(Long id, ProductDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        BeanUtil.copyProperties(dto, product);
        productMapper.updateById(product);

        // 删除旧SKU，重新插入
        productSkuMapper.delete(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, id));
        if (CollUtil.isNotEmpty(dto.getSkuList())) {
            for (ProductDTO.SkuDTO skuDTO : dto.getSkuList()) {
                ProductSku sku = new ProductSku();
                BeanUtil.copyProperties(skuDTO, sku);
                sku.setProductId(id);
                sku.setDeleted(0);
                productSkuMapper.insert(sku);
            }
        }
    }

    @Override
    public void updateProductStatus(Long id, Integer status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @Override
    public void deleteProduct(Long id) {
        productMapper.deleteById(id);
    }

    @Override
    public void addCategory(CategoryDTO dto) {
        Category category = new Category();
        BeanUtil.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(category.getParentId() == 0 ? 1 : 2);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        category.setStatus(1);
        category.setDeleted(0);
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        BeanUtil.copyProperties(dto, category);
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，不能删除");
        }
        // 检查是否有关联商品
        long productCount = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, id));
        if (productCount > 0) {
            throw new BusinessException("该分类下有商品，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public IPage<OrderVO> listAllOrders(Integer status, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);

        IPage<Order> orderPage = orderMapper.selectPage(page, wrapper);
        return orderPage.convert(this::toOrderVO);
    }

    @Override
    public void deliverOrder(String orderNo) {
        Order order = getOrderByNo(orderNo);
        if (order.getStatus() != OrderStatus.PAID.getCode()) {
            throw new BusinessException("只有待发货订单可以发货");
        }
        order.setStatus(OrderStatus.DELIVERED.getCode());
        order.setDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void refundOrder(String orderNo) {
        Order order = getOrderByNo(orderNo);
        if (order.getStatus() != OrderStatus.REFUNDING.getCode()
                && order.getStatus() != OrderStatus.PAID.getCode()) {
            throw new BusinessException("订单状态不允许退款");
        }
        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            if (sku != null) {
                sku.setStock(sku.getStock() + item.getQuantity());
                productSkuMapper.updateById(sku);
            }
        }
        order.setStatus(OrderStatus.REFUNDED.getCode());
        orderMapper.updateById(order);
    }

    @Override
    public IPage<UserVO> listUsers(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> userPage = userMapper.selectPage(page,
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
        return userPage.convert(user -> {
            UserVO vo = new UserVO();
            BeanUtil.copyProperties(user, vo);
            return vo;
        });
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTotalProducts(productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        vo.setTotalOrders(orderMapper.selectCount(null));

        // 总销售额 (已完成+待发货+待收货)
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().in(Order::getStatus,
                        OrderStatus.PAID.getCode(), OrderStatus.DELIVERED.getCode(),
                        OrderStatus.COMPLETED.getCode()));
        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalSales(totalSales);

        // 今日数据
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        List<Order> todayOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, todayStart)
                        .le(Order::getCreateTime, todayEnd));
        vo.setTodayOrders((long) todayOrders.size());

        BigDecimal todaySales = todayOrders.stream()
                .filter(o -> o.getStatus() >= OrderStatus.PAID.getCode()
                        && o.getStatus() <= OrderStatus.COMPLETED.getCode())
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodaySales(todaySales);

        // 待发货、待退款
        vo.setPendingDelivery(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.PAID.getCode())));
        vo.setPendingRefund(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.REFUNDING.getCode())));

        return vo;
    }

    private Order getOrderByNo(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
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
