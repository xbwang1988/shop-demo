package com.shop.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {

    @NotBlank(message = "商品名称不能为空")
    private String name;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private String brand;
    private String mainImage;
    private String images;
    private String description;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    private Integer stock;

    private List<SkuDTO> skuList;

    @Data
    public static class SkuDTO {
        private String skuName;
        private String attrs;
        private BigDecimal price;
        private Integer stock;
        private String image;
    }
}
