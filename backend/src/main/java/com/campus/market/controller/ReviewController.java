package com.campus.market.controller;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ReviewMapper;
import com.campus.market.model.RespBean;
import com.campus.market.model.Review;
import com.campus.market.model.TradeOrder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController extends BaseController {
    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;

    public ReviewController(ReviewMapper reviewMapper, OrderMapper orderMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public RespBean<Void> create(@RequestBody Review review) {
        validateReview(review);
        TradeOrder order = orderMapper.findById(review.getOrderId());
        if (order == null) {
            throw new BusinessException("review order not found");
        }
        Long currentUserId = currentUser().getId();
        if (!currentUserId.equals(order.getBuyerId()) && !currentUserId.equals(order.getSellerId())) {
            throw new BusinessException("review order forbidden");
        }
        if (!"DONE".equals(order.getStatus())) {
            throw new BusinessException("review order not completed");
        }
        review.setFromUserId(currentUserId);
        review.setToUserId(currentUserId.equals(order.getBuyerId()) ? order.getSellerId() : order.getBuyerId());
        reviewMapper.insert(review);
        return RespBean.ok("ok");
    }

    @GetMapping("/mine")
    public RespBean<List<Review>> mine() {
        return RespBean.ok("ok", reviewMapper.mine(currentUser().getId()));
    }

    @GetMapping("/users/{userId}")
    public RespBean<List<Review>> listByUser(@PathVariable Long userId) {
        return RespBean.ok("ok", reviewMapper.listByUser(userId));
    }

    @PutMapping("/{id}/reply")
    public RespBean<Void> reply(@PathVariable Long id, @RequestParam String reply) {
        if (!StringUtils.hasText(reply)) {
            throw new BusinessException("reply is required");
        }
        if (reviewMapper.reply(id, currentUser().getId(), reply) == 0) {
            throw new BusinessException("review not found or unauthorized");
        }
        return RespBean.ok("ok");
    }

    private void validateReview(Review review) {
        if (review == null
                || review.getOrderId() == null
                || review.getRating() == null
                || review.getRating() < 1
                || review.getRating() > 5
                || !StringUtils.hasText(review.getContent())) {
            throw new BusinessException("invalid review payload");
        }
    }
}
