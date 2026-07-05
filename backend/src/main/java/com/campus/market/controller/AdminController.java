package com.campus.market.controller;

import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.AnnouncementMapper;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.model.Announcement;
import com.campus.market.model.Category;
import com.campus.market.model.RespBean;
import com.campus.market.model.StatItem;
import com.campus.market.model.TradeOrder;
import com.campus.market.model.User;
import com.campus.market.service.OrderService;
import com.campus.market.service.ProductService;
import com.campus.market.service.UserService;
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
    private final UserService userService;
    private final ReportMapper reportMapper;
    private final AnnouncementMapper announcementMapper;

    public AdminController(ProductService productService, CategoryMapper categoryMapper, OrderService orderService, OrderMapper orderMapper, UserService userService, ReportMapper reportMapper, AnnouncementMapper announcementMapper) {
        this.productService = productService;
        this.categoryMapper = categoryMapper;
        this.orderService = orderService;
        this.orderMapper = orderMapper;
        this.userService = userService;
        this.reportMapper = reportMapper;
        this.announcementMapper = announcementMapper;
    }

    @PutMapping("/products/{id}/status")
    public RespBean<Void> productStatus(@PathVariable Long id, @RequestParam String status) {
        productService.adminChangeStatus(id, status);
        return RespBean.ok("操作成功");
    }

    @PutMapping("/products/{id}/audit")
    public RespBean<Void> auditProduct(@PathVariable Long id, @RequestParam Boolean pass, @RequestParam(required = false) String reason) {
        productService.audit(id, pass, reason);
        return RespBean.ok("审核完成");
    }

    @GetMapping("/users")
    public RespBean<List<User>> users(String keyword, String verifyStatus) {
        return RespBean.ok("查询成功", userService.list(keyword, verifyStatus));
    }

    @PutMapping("/users/{id}/verify")
    public RespBean<Void> verifyUser(@PathVariable Long id, @RequestParam String verifyStatus) {
        userService.updateVerify(id, verifyStatus);
        return RespBean.ok("实名审核已更新");
    }

    @PutMapping("/users/{id}/enabled")
    public RespBean<Void> enabledUser(@PathVariable Long id, @RequestParam Boolean enabled) {
        userService.updateEnabled(id, enabled);
        return RespBean.ok("账号状态已更新");
    }

    @PutMapping("/users/{id}/role")
    public RespBean<Void> roleUser(@PathVariable Long id, @RequestParam String role) {
        userService.updateRole(id, role);
        return RespBean.ok("角色已更新");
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

    @GetMapping("/reports")
    public RespBean<?> reports() {
        return RespBean.ok("查询成功", reportMapper.all());
    }

    @PutMapping("/reports/{id}")
    public RespBean<Void> handleReport(@PathVariable Long id, @RequestParam String status, @RequestParam(required = false) String result) {
        reportMapper.handle(id, status, result);
        return RespBean.ok("处理成功");
    }

    @GetMapping("/announcements")
    public RespBean<List<Announcement>> announcements() {
        return RespBean.ok("查询成功", announcementMapper.all());
    }

    @PostMapping("/announcements")
    public RespBean<Void> addAnnouncement(@RequestBody Announcement announcement) {
        announcementMapper.insert(announcement);
        return RespBean.ok("发布成功");
    }

    @PutMapping("/announcements/{id}")
    public RespBean<Void> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementMapper.update(announcement);
        return RespBean.ok("保存成功");
    }

    @DeleteMapping("/announcements/{id}")
    public RespBean<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementMapper.delete(id);
        return RespBean.ok("删除成功");
    }

    @GetMapping("/stats")
    public RespBean<Map<String, List<StatItem>>> stats() {
        Map<String, List<StatItem>> data = new HashMap<>();
        data.put("monthly", orderMapper.monthly());
        data.put("hotProducts", orderMapper.hotProducts());
        return RespBean.ok("查询成功", data);
    }
}
