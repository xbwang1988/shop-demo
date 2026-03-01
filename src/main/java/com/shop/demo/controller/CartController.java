package com.shop.demo.controller;

import com.shop.demo.common.result.Result;
import com.shop.demo.dto.CartItemDTO;
import com.shop.demo.service.CartService;
import com.shop.demo.vo.CartItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "购物车接口")
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    @Operation(summary = "购物车列表")
    public Result<List<CartItemVO>> listCart(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(cartService.listCart(userId));
    }

    @PostMapping("/add")
    @Operation(summary = "添加购物车")
    public Result<Void> addCart(Authentication authentication, @RequestBody @Valid CartItemDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.addCart(userId, dto);
        return Result.success();
    }

    @PutMapping("/update")
    @Operation(summary = "修改数量")
    public Result<Void> updateQuantity(Authentication authentication,
                                       @RequestParam Long skuId, @RequestParam Integer quantity) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.updateQuantity(userId, skuId, quantity);
        return Result.success();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除购物车商品")
    public Result<Void> deleteCart(Authentication authentication, @RequestParam Long skuId) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.deleteCart(userId, skuId);
        return Result.success();
    }

    @PutMapping("/check")
    @Operation(summary = "选中/取消选中")
    public Result<Void> checkItem(Authentication authentication,
                                  @RequestParam Long skuId, @RequestParam Boolean checked) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.checkItem(userId, skuId, checked);
        return Result.success();
    }

    @PutMapping("/check-all")
    @Operation(summary = "全选/取消全选")
    public Result<Void> checkAll(Authentication authentication, @RequestParam Boolean checked) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.checkAll(userId, checked);
        return Result.success();
    }
}
