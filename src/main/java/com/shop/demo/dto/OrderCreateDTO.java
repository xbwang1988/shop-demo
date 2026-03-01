package com.shop.demo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateDTO {

    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    private String remark;
    private Integer paymentType; // 1支付宝 2微信
}
