package com.campus.market.controller;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.model.Product;
import com.campus.market.model.RespBean;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        return RespBean.ok("鏀惰棌鎴愬姛");
    }

    @DeleteMapping("/{productId}")
    public RespBean<Void> remove(@PathVariable Long productId) {
        if (favoriteMapper.delete(currentUser().getId(), productId) == 0) {
            throw new BusinessException("收藏不存在或无权操作");
        }
        return RespBean.ok("鍙栨秷鏀惰棌鎴愬姛");
    }

    @GetMapping
    public RespBean<List<Product>> list() {
        return RespBean.ok("鏌ヨ鎴愬姛", favoriteMapper.listByUser(currentUser().getId()));
    }
}
