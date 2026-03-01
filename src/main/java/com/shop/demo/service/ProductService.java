package com.shop.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.demo.dto.ProductQueryDTO;
import com.shop.demo.entity.Product;
import com.shop.demo.vo.ProductDetailVO;
import com.shop.demo.vo.ProductVO;

public interface ProductService extends IService<Product> {

    IPage<ProductVO> listProducts(ProductQueryDTO query);

    ProductDetailVO getProductDetail(Long id);

    IPage<ProductVO> searchProducts(ProductQueryDTO query);
}
