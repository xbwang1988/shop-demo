package com.shop.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.demo.dto.OrderCreateDTO;
import com.shop.demo.entity.Order;
import com.shop.demo.vo.OrderConfirmVO;
import com.shop.demo.vo.OrderVO;

public interface OrderService extends IService<Order> {

    OrderConfirmVO confirmOrder(Long userId);

    String createOrder(Long userId, OrderCreateDTO dto);

    IPage<OrderVO> listOrders(Long userId, Integer status, Integer pageNum, Integer pageSize);

    OrderVO getOrderDetail(Long userId, String orderNo);

    void cancelOrder(Long userId, String orderNo);

    void payOrder(Long userId, String orderNo, Integer paymentType);

    void receiveOrder(Long userId, String orderNo);
}
