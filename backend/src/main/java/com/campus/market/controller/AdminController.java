package com.campus.market.controller;

import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.model.Category;
import com.campus.market.model.RespBean;
import com.campus.market.model.StatItem;
import com.campus.market.model.TradeOrder;
import com.campus.market.service.OrderService;
import com.campus.market.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final ProductService productService;
    private final CategoryMapper categoryMapper;
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public AdminController(ProductService productService, CategoryMapper categoryMapper, OrderService orderService, OrderMapper orderMapper) {
        this.productService = productService;
        this.categoryMapper = categoryMapper;
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @PutMapping("/products/{id}/status")
    public RespBean<Void> productStatus(@PathVariable Long id, @RequestParam String status) {
        productService.adminChangeStatus(id, status);
        return RespBean.ok("操作成功");
    }

    @GetMapping("/categories")
    public RespBean<List<Category>> categories() {
        return RespBean.ok("查询成功", categoryMapper.listAll());
    }

    @PostMapping("/categories")
    public RespBean<Void> addCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return RespBean.ok("新增成功");
    }

    @PutMapping("/categories/{id}")
    public RespBean<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.update(category);
        return RespBean.ok("修改成功");
    }

    @DeleteMapping("/categories/{id}")
    public RespBean<Void> deleteCategory(@PathVariable Long id) {
        categoryMapper.delete(id);
        return RespBean.ok("删除成功");
    }

    @GetMapping("/orders")
    public RespBean<List<TradeOrder>> orders() {
        return RespBean.ok("查询成功", orderService.all());
    }

    @GetMapping("/stats")
    public RespBean<Map<String, List<StatItem>>> stats() {
        Map<String, List<StatItem>> data = new HashMap<>();
        data.put("monthly", orderMapper.monthly());
        data.put("hotProducts", orderMapper.hotProducts());
        return RespBean.ok("查询成功", data);
    }
}
