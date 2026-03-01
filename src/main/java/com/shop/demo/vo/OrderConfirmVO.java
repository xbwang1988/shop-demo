package com.shop.demo.vo;

import com.shop.demo.entity.UserAddress;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderConfirmVO {

    private List<CartItemVO> cartItems;
    private List<UserAddress> addresses;
    private BigDecimal totalAmount;
    private BigDecimal freightAmount;
    private BigDecimal payAmount;
}
