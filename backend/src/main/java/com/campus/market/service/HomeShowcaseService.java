package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.HomeShowcaseMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.HomeShowcaseItem;
import com.campus.market.model.HomeShowcaseSlot;
import com.campus.market.model.Product;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HomeShowcaseService {
    private static final List<FallbackItem> FALLBACKS = Arrays.asList(
            new FallbackItem(1, "教材与书籍", "书本、笔记、考研资料", "/showcase/book-stack.png"),
            new FallbackItem(2, "数码设备", "电脑、平板、耳机", "/showcase/laptop.png"),
            new FallbackItem(3, "宿舍家具", "椅子、桌子、收纳", "/showcase/chair.png"),
            new FallbackItem(4, "背包与配件", "书包、收纳包、配件", "/showcase/backpack.png")
    );

    private final HomeShowcaseMapper homeShowcaseMapper;
    private final ProductMapper productMapper;
    private final CacheSupportService cacheSupportService;

    public HomeShowcaseService(HomeShowcaseMapper homeShowcaseMapper, ProductMapper productMapper, CacheSupportService cacheSupportService) {
        this.homeShowcaseMapper = homeShowcaseMapper;
        this.productMapper = productMapper;
        this.cacheSupportService = cacheSupportService;
    }

    @Cacheable(cacheNames = "homeShowcase")
    public List<HomeShowcaseItem> listPublicShowcase() {
        return buildShowcase();
    }

    public List<HomeShowcaseItem> listAdminShowcase() {
        return buildShowcase();
    }

    public long countNeedReplacement() {
        return buildShowcase().stream().filter(HomeShowcaseItem::isNeedsReplacement).count();
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignSlot(Integer slotNo, Long productId) {
        validateSlot(slotNo);
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if ("SOLD".equals(product.getStatus())) {
            throw new BusinessException("已售商品不能作为首页展示位，请先更换商品");
        }
        if (!"ON_SALE".equals(product.getStatus()) || !"APPROVED".equals(product.getAuditStatus())) {
            throw new BusinessException("只能选择已上架且已审核的商品作为首页展示位");
        }
        homeShowcaseMapper.deleteByProductId(productId);
        homeShowcaseMapper.upsert(slotNo, productId);
        evictHomeShowcase();
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearSlot(Integer slotNo) {
        validateSlot(slotNo);
        homeShowcaseMapper.deleteBySlot(slotNo);
        evictHomeShowcase();
    }

    private List<HomeShowcaseItem> buildShowcase() {
        Map<Integer, HomeShowcaseSlot> slots = new HashMap<>();
        for (HomeShowcaseSlot slot : homeShowcaseMapper.listAll()) {
            if (slot != null && slot.getSlotNo() != null) {
                slots.put(slot.getSlotNo(), slot);
            }
        }

        List<HomeShowcaseItem> items = new ArrayList<>();
        for (FallbackItem fallback : FALLBACKS) {
            HomeShowcaseSlot slot = slots.get(fallback.slotNo);
            if (slot == null || slot.getProductId() == null) {
                items.add(HomeShowcaseItem.fallback(fallback.slotNo, fallback.title, fallback.description, fallback.imageUrl));
                continue;
            }

            Product product = productMapper.findById(slot.getProductId());
            if (product == null) {
                HomeShowcaseItem item = HomeShowcaseItem.fallback(fallback.slotNo, fallback.title, fallback.description, fallback.imageUrl);
                item.setProductId(slot.getProductId());
                item.setNeedsReplacement(true);
                item.setBadgeText("待补位");
                items.add(item);
                continue;
            }

            HomeShowcaseItem item = new HomeShowcaseItem();
            item.setSlotNo(fallback.slotNo);
            item.setProductId(product.getId());
            item.setTitle(product.getTitle());
            item.setDescription(product.getDescription());
            item.setQuality(product.getQuality());
            item.setOriginalPrice(product.getOriginalPrice());
            item.setPrice(product.getPrice());
            item.setImageUrl(product.getImageUrl());
            item.setSellerName(product.getSellerName());
            item.setCategoryName(product.getCategoryName());
            item.setStatus(product.getStatus());
            item.setSource("PRODUCT");
            item.setSold("SOLD".equals(product.getStatus()));
            item.setNeedsReplacement(item.isSold());
            item.setBadgeText(item.isSold() ? "已售" : "展示中");
            items.add(item);
        }
        return items;
    }

    private void validateSlot(Integer slotNo) {
        if (slotNo == null || slotNo < 1 || slotNo > 4) {
            throw new BusinessException("首页展示位仅支持1到4号");
        }
    }

    private void evictHomeShowcase() {
        if (cacheSupportService != null) {
            cacheSupportService.evictHomeShowcase();
        }
    }

    private static class FallbackItem {
        private final int slotNo;
        private final String title;
        private final String description;
        private final String imageUrl;

        private FallbackItem(int slotNo, String title, String description, String imageUrl) {
            this.slotNo = slotNo;
            this.title = title;
            this.description = description;
            this.imageUrl = imageUrl;
        }
    }
}
