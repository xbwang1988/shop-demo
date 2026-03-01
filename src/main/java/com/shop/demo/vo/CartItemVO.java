package com.shop.demo.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CartItemVO implements Serializable {

    private Long productId;
    private Long skuId;
    private String productName;
    private String skuAttrs;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
    private Boolean checked;
    private Integer stock;
}
