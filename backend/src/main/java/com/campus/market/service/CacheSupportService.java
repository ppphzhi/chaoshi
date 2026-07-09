package com.campus.market.service;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
public class CacheSupportService {
    private final CacheManager cacheManager;

    public CacheSupportService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void evictAdminStats() {
        evictAll("adminStats");
    }

    public void evictPublicCategories() {
        evictAll("publicCategories");
    }

    public void evictPublicAnnouncements() {
        evictAll("publicAnnouncements");
    }

    public void evictHomeShowcase() {
        evictAll("homeShowcase");
    }

    public void evictProductDetail(Long id) {
        evict("productDetail", id);
    }

    public void evictUserProfile(Long id) {
        evict("userProfile", id);
    }

    private void evictAll(String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    private void evict(String cacheName, Object key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null && key != null) {
            cache.evict(key);
        }
    }
}
