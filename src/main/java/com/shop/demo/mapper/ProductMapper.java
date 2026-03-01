package com.shop.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.demo.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
