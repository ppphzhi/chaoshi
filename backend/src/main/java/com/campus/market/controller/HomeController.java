package com.campus.market.controller;

import com.campus.market.model.HomeShowcaseItem;
import com.campus.market.model.RespBean;
import com.campus.market.service.HomeShowcaseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/home")
public class HomeController extends BaseController {
    private final HomeShowcaseService homeShowcaseService;

    public HomeController(HomeShowcaseService homeShowcaseService) {
        this.homeShowcaseService = homeShowcaseService;
    }

    @GetMapping("/showcase")
    public RespBean<List<HomeShowcaseItem>> showcase() {
        return queryOk(homeShowcaseService.listPublicShowcase());
    }
}
