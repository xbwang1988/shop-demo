package com.shop.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.demo.dto.CategoryDTO;
import com.shop.demo.dto.ProductDTO;
import com.shop.demo.vo.DashboardVO;
import com.shop.demo.vo.OrderVO;
import com.shop.demo.vo.UserVO;

public interface AdminService {

    // 商品管理
    void addProduct(ProductDTO dto);

    void updateProduct(Long id, ProductDTO dto);

    void updateProductStatus(Long id, Integer status);

    void deleteProduct(Long id);

    // 分类管理
    void addCategory(CategoryDTO dto);

    void updateCategory(Long id, CategoryDTO dto);

    void deleteCategory(Long id);

    // 订单管理
    IPage<OrderVO> listAllOrders(Integer status, Integer pageNum, Integer pageSize);

    void deliverOrder(String orderNo);

    void refundOrder(String orderNo);

    // 用户管理
    IPage<UserVO> listUsers(Integer pageNum, Integer pageSize);

    void updateUserStatus(Long id, Integer status);

    // 数据统计
    DashboardVO getDashboard();
}
