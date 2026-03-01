package com.shop.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.demo.dto.AddressDTO;
import com.shop.demo.entity.UserAddress;

import java.util.List;

public interface UserAddressService extends IService<UserAddress> {

    List<UserAddress> listByUserId(Long userId);

    void addAddress(Long userId, AddressDTO dto);

    void updateAddress(Long userId, Long addressId, AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefault(Long userId, Long addressId);
}
