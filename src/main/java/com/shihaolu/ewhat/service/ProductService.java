package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.model.dto.product.ProductQueryRequest;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.vo.ProductVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author lushihao
* @description 针对表【product(商品表)】的数据库操作Service
* @createDate 2025-09-06 01:19:53
*/
public interface ProductService extends IService<Product> {

    void validProduct(Product product, boolean b);

    void deleteProduct(DeleteRequest deleteRequest, HttpServletRequest request);

    QueryWrapper<Product> getQueryWrapper(ProductQueryRequest productQueryRequest);

    Page<ProductVO> getProductVOPage(Page<Product> productPage);

    List<ProductVO> getProductVOList(List<Product> productList);
}
