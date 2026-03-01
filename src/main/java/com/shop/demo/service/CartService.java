package com.shop.demo.service;

import com.shop.demo.dto.CartItemDTO;
import com.shop.demo.vo.CartItemVO;

import java.util.List;

public interface CartService {

    List<CartItemVO> listCart(Long userId);

    void addCart(Long userId, CartItemDTO dto);

    void updateQuantity(Long userId, Long skuId, Integer quantity);

    void deleteCart(Long userId, Long skuId);

    void checkItem(Long userId, Long skuId, Boolean checked);

    void checkAll(Long userId, Boolean checked);
}
