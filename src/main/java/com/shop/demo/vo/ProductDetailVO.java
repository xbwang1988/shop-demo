package com.shop.demo.vo;

import com.shop.demo.entity.ProductSku;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDetailVO {

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private String mainImage;
    private String images;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private List<ProductSku> skuList;
}
