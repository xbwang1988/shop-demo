package com.shop.demo.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shop.demo.common.exception.BusinessException;
import com.shop.demo.dto.CartItemDTO;
import com.shop.demo.entity.Product;
import com.shop.demo.entity.ProductSku;
import com.shop.demo.mapper.ProductMapper;
import com.shop.demo.mapper.ProductSkuMapper;
import com.shop.demo.service.CartService;
import com.shop.demo.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final String CART_KEY_PREFIX = "cart:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Override
    public List<CartItemVO> listCart(Long userId) {
        String key = CART_KEY_PREFIX + userId;
        HashOperations<String, String, CartItemVO> ops = redisTemplate.opsForHash();
        Map<String, CartItemVO> entries = ops.entries(key);

        List<CartItemVO> list = new ArrayList<>(entries.values());
        // 更新价格和库存信息
        for (CartItemVO item : list) {
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            if (sku != null && sku.getPrice() != null) {
                item.setPrice(sku.getPrice());
                item.setStock(sku.getStock());
                item.setTotalPrice(sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        }
        return list;
    }

    @Override
    public void addCart(Long userId, CartItemDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        ProductSku sku = productSkuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException("SKU不存在");
        }

        String key = CART_KEY_PREFIX + userId;
        String hashKey = String.valueOf(dto.getSkuId());
        HashOperations<String, String, CartItemVO> ops = redisTemplate.opsForHash();

        CartItemVO existing = ops.get(key, hashKey);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
            existing.setTotalPrice(sku.getPrice().multiply(BigDecimal.valueOf(existing.getQuantity())));
            ops.put(key, hashKey, existing);
        } else {
            CartItemVO item = new CartItemVO();
            item.setProductId(dto.getProductId());
            item.setSkuId(dto.getSkuId());
            item.setProductName(product.getName());
            item.setSkuAttrs(sku.getAttrs());
            item.setProductImage(StrUtil.isNotBlank(sku.getImage()) ? sku.getImage() : product.getMainImage());
            item.setPrice(sku.getPrice());
            item.setQuantity(dto.getQuantity());
            item.setTotalPrice(sku.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())));
            item.setChecked(true);
            item.setStock(sku.getStock());
            ops.put(key, hashKey, item);
        }
    }

    @Override
    public void updateQuantity(Long userId, Long skuId, Integer quantity) {
        if (quantity < 1) {
            throw new BusinessException("商品数量至少为1");
        }
        if (quantity > 999) {
            throw new BusinessException("商品数量不能超过999");
        }
        String key = CART_KEY_PREFIX + userId;
        String hashKey = String.valueOf(skuId);
        HashOperations<String, String, CartItemVO> ops = redisTemplate.opsForHash();

        CartItemVO item = ops.get(key, hashKey);
        if (item == null) {
            throw new BusinessException("购物车中无此商品");
        }
        item.setQuantity(quantity);
        item.setTotalPrice(item.getPrice().multiply(BigDecimal.valueOf(quantity)));
        ops.put(key, hashKey, item);
    }

    @Override
    public void deleteCart(Long userId, Long skuId) {
        String key = CART_KEY_PREFIX + userId;
        redisTemplate.opsForHash().delete(key, String.valueOf(skuId));
    }

    @Override
    public void checkItem(Long userId, Long skuId, Boolean checked) {
        String key = CART_KEY_PREFIX + userId;
        String hashKey = String.valueOf(skuId);
        HashOperations<String, String, CartItemVO> ops = redisTemplate.opsForHash();

        CartItemVO item = ops.get(key, hashKey);
        if (item != null) {
            item.setChecked(checked);
            ops.put(key, hashKey, item);
        }
    }

    @Override
    public void checkAll(Long userId, Boolean checked) {
        String key = CART_KEY_PREFIX + userId;
        HashOperations<String, String, CartItemVO> ops = redisTemplate.opsForHash();
        Map<String, CartItemVO> entries = ops.entries(key);

        for (Map.Entry<String, CartItemVO> entry : entries.entrySet()) {
            entry.getValue().setChecked(checked);
            ops.put(key, entry.getKey(), entry.getValue());
        }
    }
}
