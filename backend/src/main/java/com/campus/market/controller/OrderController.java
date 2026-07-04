package com.campus.market.controller;

import com.campus.market.model.RespBean;
import com.campus.market.model.TradeOrder;
import com.campus.market.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController extends BaseController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{productId}")
    public RespBean<TradeOrder> create(@PathVariable Long productId) {
        return RespBean.ok("下单成功", orderService.create(productId, currentUser().getId()));
    }

    @GetMapping("/mine")
    public RespBean<List<TradeOrder>> mine() {
        return RespBean.ok("查询成功", orderService.mine(currentUser().getId()));
    }
}
