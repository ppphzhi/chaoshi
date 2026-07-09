package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.Product;
import com.campus.market.model.TradeOrder;
import com.campus.market.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderService {
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public OrderService(ProductMapper productMapper, OrderMapper orderMapper) {
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public TradeOrder create(Long productId, User buyer) {
        if (!"APPROVED".equals(buyer.getVerifyStatus()) && !"ROLE_ADMIN".equals(buyer.getRole()) && !"ROLE_SUPER_ADMIN".equals(buyer.getRole())) {
            throw new BusinessException("实名认证审核通过后才可下单");
        }
        Product product = productMapper.lockById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (buyer.getId().equals(product.getUserId())) {
            throw new BusinessException("不能购买自己发布的商品");
        }
        if (!"ON_SALE".equals(product.getStatus()) || !"APPROVED".equals(product.getAuditStatus())) {
            throw new BusinessException("商品未上架、未审核或已被预定");
        }
        productMapper.updateStatus(productId, "RESERVED");
        TradeOrder order = new TradeOrder();
        order.setOrderNo("O" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + productId);
        order.setProductId(productId);
        order.setBuyerId(buyer.getId());
        order.setSellerId(product.getUserId());
        order.setPrice(product.getPrice());
        order.setStatus("PENDING_CONFIRM");
        orderMapper.insert(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void complete(Long orderId, Long userId) {
        TradeOrder order = orderMapper.lockById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSellerId())) {
            throw new BusinessException("无权操作该订单");
        }
        if (!"PENDING_CONFIRM".equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不可确认完成");
        }
        orderMapper.updateStatus(orderId, "DONE", null);
        productMapper.updateStatus(order.getProductId(), "SOLD");
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, Long userId, String reason) {
        TradeOrder order = orderMapper.lockById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSellerId())) {
            throw new BusinessException("无权操作该订单");
        }
        if (!"PENDING_CONFIRM".equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不可取消");
        }
        orderMapper.updateStatus(orderId, "CANCELLED", reason);
        productMapper.updateStatus(order.getProductId(), "ON_SALE");
    }

    public List<TradeOrder> mine(Long userId) {
        return orderMapper.listMine(userId);
    }

    public TradeOrder getForUser(Long orderId, Long userId) {
        TradeOrder order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSellerId())) {
            throw new BusinessException("无权查看该订单");
        }
        return order;
    }

    public List<TradeOrder> all() {
        return orderMapper.listAll();
    }
}
