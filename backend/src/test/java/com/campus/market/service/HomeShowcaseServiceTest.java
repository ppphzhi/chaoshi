package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.HomeShowcaseMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.HomeShowcaseItem;
import com.campus.market.model.HomeShowcaseSlot;
import com.campus.market.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeShowcaseServiceTest {
    @Mock
    private HomeShowcaseMapper homeShowcaseMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private CacheSupportService cacheSupportService;

    @InjectMocks
    private HomeShowcaseService homeShowcaseService;

    @Test
    void listPublicShowcaseBuildsFourSlotsAndMarksSoldItems() {
        when(homeShowcaseMapper.listAll()).thenReturn(Arrays.asList(
                slot(1, 11L),
                slot(3, 12L)
        ));
        when(productMapper.findById(11L)).thenReturn(product(11L, "ON_SALE", "APPROVED"));
        when(productMapper.findById(12L)).thenReturn(product(12L, "SOLD", "APPROVED"));

        List<HomeShowcaseItem> items = homeShowcaseService.listPublicShowcase();

        assertEquals(4, items.size());
        assertEquals(1, items.get(0).getSlotNo());
        assertEquals("PRODUCT", items.get(0).getSource());
        assertFalse(items.get(0).isSold());
        assertEquals(3, items.get(2).getSlotNo());
        assertEquals("已售", items.get(2).getBadgeText());
        assertTrue(items.get(2).isNeedsReplacement());
        assertEquals("STATIC", items.get(1).getSource());
    }

    @Test
    void assignSlotRejectsSoldProductsBeforeSaving() {
        when(productMapper.findById(99L)).thenReturn(product(99L, "SOLD", "APPROVED"));

        try {
            homeShowcaseService.assignSlot(2, 99L);
        } catch (BusinessException ex) {
            assertEquals("已售商品不能作为首页展示位，请先更换商品", ex.getMessage());
            return;
        }

        throw new AssertionError("expected BusinessException");
    }

    @Test
    void assignSlotSavesSelectionAndClearsCache() {
        when(productMapper.findById(20L)).thenReturn(product(20L, "ON_SALE", "APPROVED"));

        homeShowcaseService.assignSlot(2, 20L);

        verify(homeShowcaseMapper).upsert(2, 20L);
        verify(cacheSupportService).evictHomeShowcase();
    }

    private static HomeShowcaseSlot slot(int slotNo, Long productId) {
        HomeShowcaseSlot slot = new HomeShowcaseSlot();
        slot.setSlotNo(slotNo);
        slot.setProductId(productId);
        return slot;
    }

    private static Product product(Long id, String status, String auditStatus) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        product.setAuditStatus(auditStatus);
        product.setTitle("Item " + id);
        product.setPrice(new BigDecimal("12.00"));
        product.setSellerName("seller");
        product.setCategoryName("category");
        product.setImageUrl("cover.png");
        return product;
    }
}
