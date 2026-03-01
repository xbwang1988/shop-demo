package com.shop.demo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.demo.common.exception.BusinessException;
import com.shop.demo.dto.ProductQueryDTO;
import com.shop.demo.entity.Category;
import com.shop.demo.entity.Product;
import com.shop.demo.entity.ProductSku;
import com.shop.demo.mapper.ProductMapper;
import com.shop.demo.mapper.ProductSkuMapper;
import com.shop.demo.service.CategoryService;
import com.shop.demo.service.ProductService;
import com.shop.demo.vo.ProductDetailVO;
import com.shop.demo.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductSkuMapper productSkuMapper;
    private final CategoryService categoryService;

    @Override
    public IPage<ProductVO> listProducts(ProductQueryDTO query) {
        Page<Product> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Product> wrapper = buildQueryWrapper(query);
        wrapper.eq(Product::getStatus, 1);
        applySorting(wrapper, query.getSortBy());

        IPage<Product> productPage = page(page, wrapper);
        return productPage.convert(this::toProductVO);
    }

    @Override
    public ProductDetailVO getProductDetail(Long id) {
        Product product = getById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }

        ProductDetailVO vo = new ProductDetailVO();
        BeanUtil.copyProperties(product, vo);

        // 分类名称
        Category category = categoryService.getById(product.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        // SKU列表
        List<ProductSku> skuList = productSkuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>()
                        .eq(ProductSku::getProductId, id));
        vo.setSkuList(skuList);

        return vo;
    }

    @Override
    public IPage<ProductVO> searchProducts(ProductQueryDTO query) {
        Page<Product> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Product::getName, query.getKeyword())
                    .or()
                    .like(Product::getDescription, query.getKeyword()));
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        if (StrUtil.isNotBlank(query.getBrand())) {
            wrapper.eq(Product::getBrand, query.getBrand());
        }

        applySorting(wrapper, query.getSortBy());
        IPage<Product> productPage = page(page, wrapper);
        return productPage.convert(this::toProductVO);
    }

    private LambdaQueryWrapper<Product> buildQueryWrapper(ProductQueryDTO query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.like(Product::getName, query.getKeyword());
        }
        if (StrUtil.isNotBlank(query.getBrand())) {
            wrapper.eq(Product::getBrand, query.getBrand());
        }
        return wrapper;
    }

    private void applySorting(LambdaQueryWrapper<Product> wrapper, Integer sortBy) {
        if (sortBy == null || sortBy == 0) {
            wrapper.orderByDesc(Product::getCreateTime);
        } else if (sortBy == 1) {
            wrapper.orderByAsc(Product::getPrice);
        } else if (sortBy == 2) {
            wrapper.orderByDesc(Product::getPrice);
        } else if (sortBy == 3) {
            wrapper.orderByDesc(Product::getSales);
        }
    }

    private ProductVO toProductVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtil.copyProperties(product, vo);
        Category category = categoryService.getById(product.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        return vo;
    }
}
