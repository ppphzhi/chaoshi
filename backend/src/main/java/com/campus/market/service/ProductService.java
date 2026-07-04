package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.PageResult;
import com.campus.market.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public PageResult<Product> page(String keyword, Long categoryId, String status, Integer page, Integer size) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int offset = (current - 1) * pageSize;
        return new PageResult<>(productMapper.count(keyword, categoryId, status), productMapper.page(keyword, categoryId, status, offset, pageSize));
    }

    public Product get(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    public Product create(Product product, Long userId) {
        product.setUserId(userId);
        productMapper.insert(product);
        return product;
    }

    public void update(Product product, Long userId) {
        product.setUserId(userId);
        if (productMapper.updateByOwner(product) == 0) {
            throw new BusinessException("只能修改自己的商品");
        }
    }

    public void changeOwnerStatus(Long id, Long userId, String status) {
        if (productMapper.updateStatusByOwner(id, userId, status) == 0) {
            throw new BusinessException("商品不存在、已售出或无权限操作");
        }
    }

    public void adminChangeStatus(Long id, String status) {
        if (productMapper.updateStatus(id, status) == 0) {
            throw new BusinessException("商品不存在");
        }
    }

    public List<Product> mine(Long userId) {
        return productMapper.listMine(userId);
    }
}
