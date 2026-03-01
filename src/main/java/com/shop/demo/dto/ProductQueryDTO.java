package com.shop.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ProductQueryDTO {

    private Long categoryId;
    private String keyword;
    private String brand;
    private Integer sortBy; // 0默认 1价格升 2价格降 3销量降
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数不能超过100")
    private Integer pageSize = 10;
}
