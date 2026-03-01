package com.shop.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.demo.common.result.Result;
import com.shop.demo.dto.OrderCreateDTO;
import com.shop.demo.service.OrderService;
import com.shop.demo.vo.OrderConfirmVO;
import com.shop.demo.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Tag(name = "订单接口")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/confirm")
    @Operation(summary = "确认订单(预览)")
    public Result<OrderConfirmVO> confirmOrder(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.confirmOrder(userId));
    }

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public Result<String> createOrder(Authentication authentication, @RequestBody @Valid OrderCreateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.createOrder(userId, dto));
    }

    @GetMapping("/list")
    @Operation(summary = "订单列表")
    public Result<IPage<OrderVO>> listOrders(Authentication authentication,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.listOrders(userId, status, pageNum, pageSize));
    }

    @GetMapping("/{orderNo}")
    @Operation(summary = "订单详情")
    public Result<OrderVO> getOrderDetail(Authentication authentication, @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(orderService.getOrderDetail(userId, orderNo));
    }

    @PutMapping("/{orderNo}/cancel")
    @Operation(summary = "取消订单")
    public Result<Void> cancelOrder(Authentication authentication, @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.cancelOrder(userId, orderNo);
        return Result.success();
    }

    @PostMapping("/{orderNo}/pay")
    @Operation(summary = "模拟支付")
    public Result<Void> payOrder(Authentication authentication, @PathVariable String orderNo,
                                  @RequestParam(defaultValue = "1") Integer paymentType) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.payOrder(userId, orderNo, paymentType);
        return Result.success();
    }

    @PutMapping("/{orderNo}/receive")
    @Operation(summary = "确认收货")
    public Result<Void> receiveOrder(Authentication authentication, @PathVariable String orderNo) {
        Long userId = (Long) authentication.getPrincipal();
        orderService.receiveOrder(userId, orderNo);
        return Result.success();
    }
}
