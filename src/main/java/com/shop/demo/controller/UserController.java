package com.shop.demo.controller;

import com.shop.demo.common.result.Result;
import com.shop.demo.dto.*;
import com.shop.demo.entity.UserAddress;
import com.shop.demo.service.UserAddressService;
import com.shop.demo.service.UserService;
import com.shop.demo.vo.LoginVO;
import com.shop.demo.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户接口")
public class UserController {

    private final UserService userService;
    private final UserAddressService userAddressService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@RequestBody @Valid UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@RequestBody @Valid UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @GetMapping("/info")
    @Operation(summary = "获取个人信息")
    public Result<UserVO> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(userService.getUserInfo(userId));
    }

    @PutMapping("/info")
    @Operation(summary = "更新个人信息")
    public Result<Void> updateUserInfo(Authentication authentication, @RequestBody UserUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public Result<Void> updatePassword(Authentication authentication, @RequestBody @Valid PasswordUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updatePassword(userId, dto);
        return Result.success();
    }

    @GetMapping("/address/list")
    @Operation(summary = "地址列表")
    public Result<List<UserAddress>> listAddress(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(userAddressService.listByUserId(userId));
    }

    @PostMapping("/address")
    @Operation(summary = "新增地址")
    public Result<Void> addAddress(Authentication authentication, @RequestBody @Valid AddressDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userAddressService.addAddress(userId, dto);
        return Result.success();
    }

    @PutMapping("/address/{id}")
    @Operation(summary = "修改地址")
    public Result<Void> updateAddress(Authentication authentication,
                                      @PathVariable Long id, @RequestBody @Valid AddressDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userAddressService.updateAddress(userId, id, dto);
        return Result.success();
    }

    @DeleteMapping("/address/{id}")
    @Operation(summary = "删除地址")
    public Result<Void> deleteAddress(Authentication authentication, @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        userAddressService.deleteAddress(userId, id);
        return Result.success();
    }

    @PutMapping("/address/{id}/default")
    @Operation(summary = "设为默认地址")
    public Result<Void> setDefaultAddress(Authentication authentication, @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        userAddressService.setDefault(userId, id);
        return Result.success();
    }
}
