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
        return RespBean.ok("预定成功，等待线下交易确认", orderService.create(productId, currentUser()));
    }

    @GetMapping("/mine")
    public RespBean<List<TradeOrder>> mine() {
        return RespBean.ok("查询成功", orderService.mine(currentUser().getId()));
    }

    @GetMapping("/{id}")
    public RespBean<TradeOrder> detail(@PathVariable Long id) {
        return RespBean.ok("查询成功", orderService.getForUser(id, currentUser().getId()));
    }

    @PutMapping("/{id}/complete")
    public RespBean<Void> complete(@PathVariable Long id) {
        orderService.complete(id, currentUser().getId());
        return RespBean.ok("交易已完成");
    }

    @PutMapping("/{id}/cancel")
    public RespBean<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        orderService.cancel(id, currentUser().getId(), reason);
        return RespBean.ok("订单已取消");
    }
}
