package com.shop.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.demo.common.result.Result;
import com.shop.demo.dto.CategoryDTO;
import com.shop.demo.dto.ProductDTO;
import com.shop.demo.service.AdminService;
import com.shop.demo.vo.DashboardVO;
import com.shop.demo.vo.OrderVO;
import com.shop.demo.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Validated
@Tag(name = "后台管理接口")
public class AdminController {

    private final AdminService adminService;

    // ===== 商品管理 =====

    @PostMapping("/product")
    @Operation(summary = "新增商品")
    public Result<Void> addProduct(@RequestBody @Valid ProductDTO dto) {
        adminService.addProduct(dto);
        return Result.success();
    }

    @PutMapping("/product/{id}")
    @Operation(summary = "修改商品")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody @Valid ProductDTO dto) {
        adminService.updateProduct(id, dto);
        return Result.success();
    }

    @PutMapping("/product/{id}/status")
    @Operation(summary = "上下架商品")
    public Result<Void> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateProductStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/product/{id}")
    @Operation(summary = "删除商品")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return Result.success();
    }

    // ===== 分类管理 =====

    @PostMapping("/category")
    @Operation(summary = "新增分类")
    public Result<Void> addCategory(@RequestBody @Valid CategoryDTO dto) {
        adminService.addCategory(dto);
        return Result.success();
    }

    @PutMapping("/category/{id}")
    @Operation(summary = "修改分类")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody @Valid CategoryDTO dto) {
        adminService.updateCategory(id, dto);
        return Result.success();
    }

    @DeleteMapping("/category/{id}")
    @Operation(summary = "删除分类")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return Result.success();
    }

    // ===== 订单管理 =====

    @GetMapping("/order/list")
    @Operation(summary = "订单管理列表")
    public Result<IPage<OrderVO>> listAllOrders(@RequestParam(required = false) Integer status,
                                                 @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
                                                 @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize) {
        return Result.success(adminService.listAllOrders(status, pageNum, pageSize));
    }

    @PutMapping("/order/{orderNo}/deliver")
    @Operation(summary = "发货")
    public Result<Void> deliverOrder(@PathVariable String orderNo) {
        adminService.deliverOrder(orderNo);
        return Result.success();
    }

    @PutMapping("/order/{orderNo}/refund")
    @Operation(summary = "退款")
    public Result<Void> refundOrder(@PathVariable String orderNo) {
        adminService.refundOrder(orderNo);
        return Result.success();
    }

    // ===== 用户管理 =====

    @GetMapping("/user/list")
    @Operation(summary = "用户列表")
    public Result<IPage<UserVO>> listUsers(@RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
                                            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize) {
        return Result.success(adminService.listUsers(pageNum, pageSize));
    }

    @PutMapping("/user/{id}/status")
    @Operation(summary = "禁用/启用用户")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return Result.success();
    }

    // ===== 数据统计 =====

    @GetMapping("/stats/dashboard")
    @Operation(summary = "数据统计面板")
    public Result<DashboardVO> getDashboard() {
        return Result.success(adminService.getDashboard());
    }
}
