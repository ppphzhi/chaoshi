package com.campus.market.controller;

import com.campus.market.mapper.CategoryMapper;
import com.campus.market.model.Category;
import com.campus.market.model.RespBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public RespBean<List<Category>> list() {
        return RespBean.ok("查询成功", categoryMapper.listEnabled());
    }
}
