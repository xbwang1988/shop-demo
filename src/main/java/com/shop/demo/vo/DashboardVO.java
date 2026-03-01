package com.shop.demo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardVO {

    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private BigDecimal totalSales;
    private Long todayOrders;
    private BigDecimal todaySales;
    private Long pendingDelivery;
    private Long pendingRefund;
}
