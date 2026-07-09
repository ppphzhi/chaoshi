package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.PageResult;
import com.campus.market.model.Product;
import com.campus.market.model.User;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public PageResult<Product> page(String keyword, Long categoryId, String status, String auditStatus, String quality, BigDecimal minPrice, BigDecimal maxPrice, String sort, Integer page, Integer size) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int offset = (current - 1) * pageSize;
        return new PageResult<>(
                productMapper.count(keyword, categoryId, status, auditStatus, quality, minPrice, maxPrice),
                productMapper.page(keyword, categoryId, status, auditStatus, quality, minPrice, maxPrice, sort, offset, pageSize)
        );
    }

    public Product get(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    public Product create(Product product, User user) {
        assertVerified(user);
        validateProduct(product);
        product.setUserId(user.getId());
        if (product.getImageUrl() == null || product.getImageUrl().isEmpty()) {
            product.setImageUrl(firstImage(product.getImageUrls()));
        }
        productMapper.insert(product);
        return product;
    }

    public void update(Product product, User user) {
        assertVerified(user);
        validateProduct(product);
        product.setUserId(user.getId());
        if (product.getImageUrl() == null || product.getImageUrl().isEmpty()) {
            product.setImageUrl(firstImage(product.getImageUrls()));
        }
        if (productMapper.updateByOwner(product) == 0) {
            throw new BusinessException("只能修改自己的未售出商品");
        }
    }

    public void changeOwnerStatus(Long id, Long userId, String status) {
        validateStatus(status);
        if (productMapper.updateStatusByOwner(id, userId, status) == 0) {
            throw new BusinessException("商品不存在、已售出或无权限操作");
        }
    }

    public void adminChangeStatus(Long id, String status) {
        validateStatus(status);
        if (productMapper.updateStatus(id, status) == 0) {
            throw new BusinessException("商品不存在");
        }
    }

    public void audit(Long id, Boolean pass, String reason) {
        if (pass == null) {
            throw new BusinessException("请提供审核结果");
        }
        if (!Boolean.TRUE.equals(pass) && !StringUtils.hasText(reason)) {
            throw new BusinessException("请填写驳回原因");
        }
        String auditStatus = Boolean.TRUE.equals(pass) ? "APPROVED" : "REJECTED";
        String status = Boolean.TRUE.equals(pass) ? "ON_SALE" : "REJECTED";
        productMapper.audit(id, auditStatus, status, reason);
    }

    public void delete(Long id, Long userId) {
        if (productMapper.deleteByOwner(id, userId) == 0) {
            throw new BusinessException("只能删除自己的未售出商品");
        }
    }

    public List<Product> mine(Long userId) {
        return productMapper.listMine(userId);
    }

    private void assertVerified(User user) {
        if (!"APPROVED".equals(user.getVerifyStatus()) && !"ROLE_ADMIN".equals(user.getRole()) && !"ROLE_SUPER_ADMIN".equals(user.getRole())) {
            throw new BusinessException("实名认证审核通过后才可发布或交易");
        }
    }

    private void validateProduct(Product product) {
        if (product == null
                || product.getCategoryId() == null
                || !StringUtils.hasText(product.getTitle())
                || product.getPrice() == null) {
            throw new BusinessException("请填写完整的商品信息");
        }
    }

    private void validateStatus(String status) {
        if (!"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            throw new BusinessException("商品状态不合法");
        }
    }

    private String firstImage(String imageUrls) {
        if (imageUrls == null || imageUrls.trim().isEmpty()) {
            return null;
        }
        return imageUrls.split(",")[0];
    }
}
