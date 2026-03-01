package com.shop.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.demo.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
