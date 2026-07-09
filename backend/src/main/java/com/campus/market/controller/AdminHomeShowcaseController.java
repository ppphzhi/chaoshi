package com.campus.market.controller;

import com.campus.market.model.HomeShowcaseItem;
import com.campus.market.model.RespBean;
import com.campus.market.service.HomeShowcaseService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/home-showcase")
public class AdminHomeShowcaseController extends BaseController {
    private final HomeShowcaseService homeShowcaseService;

    public AdminHomeShowcaseController(HomeShowcaseService homeShowcaseService) {
        this.homeShowcaseService = homeShowcaseService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN_PRODUCT_MANAGE')")
    public RespBean<List<HomeShowcaseItem>> list() {
        return queryOk(homeShowcaseService.listAdminShowcase());
    }

    @PutMapping("/{slotNo}")
    @PreAuthorize("hasAuthority('ADMIN_PRODUCT_MANAGE')")
    public RespBean<Void> assign(@PathVariable Integer slotNo, @RequestParam Long productId) {
        homeShowcaseService.assignSlot(slotNo, productId);
        return actionOk("首页展示位已更新");
    }

    @DeleteMapping("/{slotNo}")
    @PreAuthorize("hasAuthority('ADMIN_PRODUCT_MANAGE')")
    public RespBean<Void> clear(@PathVariable Integer slotNo) {
        homeShowcaseService.clearSlot(slotNo);
        return actionOk("首页展示位已清空");
    }
}
