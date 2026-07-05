package com.campus.market.controller;

import com.campus.market.mapper.ReviewMapper;
import com.campus.market.model.RespBean;
import com.campus.market.model.Review;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController extends BaseController {
    private final ReviewMapper reviewMapper;

    public ReviewController(ReviewMapper reviewMapper) {
        this.reviewMapper = reviewMapper;
    }

    @PostMapping
    public RespBean<Void> create(@RequestBody Review review) {
        review.setFromUserId(currentUser().getId());
        reviewMapper.insert(review);
        return RespBean.ok("评价成功");
    }

    @GetMapping("/mine")
    public RespBean<List<Review>> mine() {
        return RespBean.ok("查询成功", reviewMapper.mine(currentUser().getId()));
    }

    @GetMapping("/users/{userId}")
    public RespBean<List<Review>> listByUser(@PathVariable Long userId) {
        return RespBean.ok("查询成功", reviewMapper.listByUser(userId));
    }

    @PutMapping("/{id}/reply")
    public RespBean<Void> reply(@PathVariable Long id, @RequestParam String reply) {
        reviewMapper.reply(id, currentUser().getId(), reply);
        return RespBean.ok("回复成功");
    }
}
