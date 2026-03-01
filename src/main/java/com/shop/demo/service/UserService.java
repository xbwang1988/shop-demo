package com.shop.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.demo.dto.PasswordUpdateDTO;
import com.shop.demo.dto.UserLoginDTO;
import com.shop.demo.dto.UserRegisterDTO;
import com.shop.demo.dto.UserUpdateDTO;
import com.shop.demo.entity.User;
import com.shop.demo.vo.LoginVO;
import com.shop.demo.vo.UserVO;

public interface UserService extends IService<User> {

    void register(UserRegisterDTO dto);

    LoginVO login(UserLoginDTO dto);

    UserVO getUserInfo(Long userId);

    void updateUserInfo(Long userId, UserUpdateDTO dto);

    void updatePassword(Long userId, PasswordUpdateDTO dto);
}
