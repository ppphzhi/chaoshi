package com.campus.market.support;

import com.campus.market.model.PageResult;

import java.util.List;

public final class PagingSupport {
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private PagingSupport() {
    }

    public static int page(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    public static int size(Integer size) {
        return size == null || size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
    }

    public static int offset(Integer page, Integer size) {
        return (page(page) - 1) * size(size);
    }

    public static <T> PageResult<T> result(Long total, List<T> rows) {
        return new PageResult<>(total, rows);
    }
}
