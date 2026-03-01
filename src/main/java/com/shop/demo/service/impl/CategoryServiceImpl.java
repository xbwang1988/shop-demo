package com.shop.demo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.demo.entity.Category;
import com.shop.demo.mapper.CategoryMapper;
import com.shop.demo.service.CategoryService;
import com.shop.demo.vo.CategoryTreeVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<CategoryTreeVO> getCategoryTree() {
        List<Category> allCategories = list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));

        List<CategoryTreeVO> voList = allCategories.stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return buildTree(voList, 0L);
    }

    private List<CategoryTreeVO> buildTree(List<CategoryTreeVO> list, Long parentId) {
        List<CategoryTreeVO> tree = new ArrayList<>();
        for (CategoryTreeVO vo : list) {
            if (parentId.equals(vo.getParentId())) {
                vo.setChildren(buildTree(list, vo.getId()));
                tree.add(vo);
            }
        }
        return tree;
    }

    private CategoryTreeVO toVO(Category category) {
        CategoryTreeVO vo = new CategoryTreeVO();
        BeanUtil.copyProperties(category, vo);
        return vo;
    }
}
