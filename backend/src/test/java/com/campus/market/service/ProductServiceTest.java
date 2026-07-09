package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.PageResult;
import com.campus.market.model.Product;
import com.campus.market.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    @Test
    void blackBox_getExistingProductReturnsProduct() {
        Product product = product(11L, 5L);
        when(productMapper.findById(11L)).thenReturn(product);

        Product result = productService.get(11L);

        assertSame(product, result);
    }

    @Test
    void blackBox_getMissingProductThrowsBusinessException() {
        when(productMapper.findById(404L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> productService.get(404L));
    }

    @Test
    void blackBox_createApprovedUserReturnsProductWithOwnerAndCoverImage() {
        User seller = user(7L, "APPROVED", "ROLE_USER");
        Product product = product(null, null);
        product.setImageUrls("cover.jpg,detail.jpg");

        Product result = productService.create(product, seller);

        assertSame(product, result);
        assertEquals(7L, result.getUserId());
        assertEquals("cover.jpg", result.getImageUrl());
        verify(productMapper).insert(product);
    }

    @Test
    void whiteBox_createRejectsUnverifiedUserBeforeCallingMapper() {
        User seller = user(7L, "PENDING", "ROLE_USER");

        assertThrows(BusinessException.class, () -> productService.create(product(null, null), seller));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_createRejectsBlankRequiredFieldsBeforeCallingMapper() {
        User seller = user(7L, "APPROVED", "ROLE_USER");
        Product product = new Product();
        product.setCategoryId(null);
        product.setTitle(" ");
        product.setPrice(null);

        assertThrows(BusinessException.class, () -> productService.create(product, seller));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_auditRejectsNullPassBeforeMapperCall() {
        assertThrows(BusinessException.class, () -> productService.audit(9L, null, null));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_pageNormalizesInvalidPaginationToFirstPage() {
        List<Product> rows = Collections.singletonList(product(1L, 2L));
        when(productMapper.count(null, null, null, null, null, null, null)).thenReturn(1L);
        when(productMapper.page(null, null, null, null, null, null, null, "priceAsc", 0, 10)).thenReturn(rows);

        PageResult<Product> result = productService.page(null, null, null, null, null, null, null, "priceAsc", 0, -5);

        assertEquals(1L, result.getTotal());
        assertSame(rows, result.getRows());
        verify(productMapper).page(null, null, null, null, null, null, null, "priceAsc", 0, 10);
    }

    @Test
    void whiteBox_updateOwnerFailureThrowsBusinessException() {
        User seller = user(7L, "APPROVED", "ROLE_USER");
        Product product = product(9L, null);
        when(productMapper.updateByOwner(product)).thenReturn(0);

        assertThrows(BusinessException.class, () -> productService.update(product, seller));

        assertEquals(7L, product.getUserId());
    }

    @Test
    void whiteBox_updateRejectsBlankRequiredFieldsBeforeCallingMapper() {
        User seller = user(7L, "APPROVED", "ROLE_USER");
        Product product = new Product();
        product.setId(9L);
        product.setCategoryId(null);
        product.setTitle("");
        product.setPrice(null);

        assertThrows(BusinessException.class, () -> productService.update(product, seller));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_changeOwnerStatusRejectsUnknownStatus() {
        assertThrows(BusinessException.class, () -> productService.changeOwnerStatus(9L, 7L, "PENDING"));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_adminChangeStatusRejectsUnknownStatus() {
        assertThrows(BusinessException.class, () -> productService.adminChangeStatus(9L, "PENDING"));

        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_auditMapsPassFlagToStoredStatuses() {
        productService.audit(9L, true, null);
        productService.audit(10L, false, "bad photos");

        verify(productMapper).audit(9L, "APPROVED", "ON_SALE", null);
        verify(productMapper).audit(10L, "REJECTED", "REJECTED", "bad photos");
    }

    @Test
    void whiteBox_deleteOwnerFailureThrowsBusinessException() {
        when(productMapper.deleteByOwner(9L, 7L)).thenReturn(0);

        assertThrows(BusinessException.class, () -> productService.delete(9L, 7L));

        verify(productMapper, never()).updateStatus(9L, "SOLD");
    }

    private static Product product(Long id, Long userId) {
        Product product = new Product();
        product.setId(id);
        product.setUserId(userId);
        product.setCategoryId(1L);
        product.setTitle("Used book");
        product.setPrice(new BigDecimal("25.00"));
        return product;
    }

    private static User user(Long id, String verifyStatus, String role) {
        User user = new User();
        user.setId(id);
        user.setVerifyStatus(verifyStatus);
        user.setRole(role);
        return user;
    }
}
