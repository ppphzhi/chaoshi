package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.Product;
import com.campus.market.model.TradeOrder;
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
    public TradeOrder create(Long productId, Long buyerId) {
        Product product = productMapper.lockById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (buyerId.equals(product.getUserId())) {
            throw new BusinessException("不能购买自己发布的商品");
        }
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException("商品已下架或已售出");
        }
        productMapper.updateStatus(productId, "SOLD");
        TradeOrder order = new TradeOrder();
        order.setOrderNo("O" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + productId);
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setPrice(product.getPrice());
        order.setStatus("DONE");
        orderMapper.insert(order);
        return order;
    }

    public List<TradeOrder> mine(Long userId) {
        return orderMapper.listMine(userId);
    }

    public List<TradeOrder> all() {
        return orderMapper.listAll();
    }
}
