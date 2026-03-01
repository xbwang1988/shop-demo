package com.shop.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.demo.entity.ProductSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSku> {

    /**
     * 原子扣减库存，防止超卖
     * @return 影响行数，0表示库存不足
     */
    @Update("UPDATE t_product_sku SET stock = stock - #{quantity} WHERE id = #{skuId} AND stock >= #{quantity} AND deleted = 0")
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    /**
     * 原子恢复库存
     */
    @Update("UPDATE t_product_sku SET stock = stock + #{quantity} WHERE id = #{skuId} AND deleted = 0")
    int restoreStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
