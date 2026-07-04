package com.campus.market.controller;

import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.model.Product;
import com.campus.market.model.RespBean;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/favorites")
public class FavoriteController extends BaseController {
    private final FavoriteMapper favoriteMapper;

    public FavoriteController(FavoriteMapper favoriteMapper) {
        this.favoriteMapper = favoriteMapper;
    }

    @PostMapping("/{productId}")
    public RespBean<Void> add(@PathVariable Long productId) {
        favoriteMapper.insert(currentUser().getId(), productId);
        return RespBean.ok("收藏成功");
    }

    @DeleteMapping("/{productId}")
    public RespBean<Void> remove(@PathVariable Long productId) {
        favoriteMapper.delete(currentUser().getId(), productId);
        return RespBean.ok("取消收藏成功");
    }

    @GetMapping
    public RespBean<List<Product>> list() {
        return RespBean.ok("查询成功", favoriteMapper.listByUser(currentUser().getId()));
    }
}
