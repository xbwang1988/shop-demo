package com.shop.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.demo.entity.Category;
import com.shop.demo.vo.CategoryTreeVO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<CategoryTreeVO> getCategoryTree();
}
