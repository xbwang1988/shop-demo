package com.shop.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.demo.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}
