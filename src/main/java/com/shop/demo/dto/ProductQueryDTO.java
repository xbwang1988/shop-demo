package com.shop.demo.dto;

import lombok.Data;

@Data
public class ProductQueryDTO {

    private Long categoryId;
    private String keyword;
    private String brand;
    private Integer sortBy; // 0默认 1价格升 2价格降 3销量降
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
