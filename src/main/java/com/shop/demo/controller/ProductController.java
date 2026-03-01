package com.shop.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.demo.common.result.Result;
import com.shop.demo.dto.ProductQueryDTO;
import com.shop.demo.service.ProductService;
import com.shop.demo.vo.ProductDetailVO;
import com.shop.demo.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "商品接口")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    @Operation(summary = "商品列表")
    public Result<IPage<ProductVO>> listProducts(@Valid ProductQueryDTO query) {
        return Result.success(productService.listProducts(query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情")
    public Result<ProductDetailVO> getProductDetail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }

    @GetMapping("/search")
    @Operation(summary = "商品搜索")
    public Result<IPage<ProductVO>> searchProducts(@Valid ProductQueryDTO query) {
        return Result.success(productService.searchProducts(query));
    }
}
