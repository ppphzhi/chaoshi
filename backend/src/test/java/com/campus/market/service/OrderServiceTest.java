package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.model.Product;
import com.campus.market.model.TradeOrder;
import com.campus.market.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private ProductMapper productMapper;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    @Test
    void blackBox_createAvailableProductReturnsPendingOrder() {
        User buyer = user(2L, "APPROVED", "ROLE_USER");
        Product product = product(10L, 1L, "ON_SALE", "APPROVED");
        when(productMapper.lockById(10L)).thenReturn(product);

        TradeOrder order = orderService.create(10L, buyer);

        assertEquals(10L, order.getProductId());
        assertEquals(2L, order.getBuyerId());
        assertEquals(1L, order.getSellerId());
        assertEquals(new BigDecimal("88.50"), order.getPrice());
        assertEquals("PENDING_CONFIRM", order.getStatus());
        assertTrue(order.getOrderNo().matches("O\\d{17}10"));
        verify(productMapper).updateStatus(10L, "RESERVED");
        verify(orderMapper).insert(order);
    }

    @Test
    void blackBox_completePendingOrderMarksOrderDoneAndProductSold() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "PENDING_CONFIRM");
        when(orderMapper.lockById(100L)).thenReturn(order);

        orderService.complete(100L, 2L);

        verify(orderMapper).updateStatus(100L, "DONE", null);
        verify(productMapper).updateStatus(10L, "SOLD");
    }

    @Test
    void blackBox_cancelPendingOrderRestoresProductOnSale() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "PENDING_CONFIRM");
        when(orderMapper.lockById(100L)).thenReturn(order);

        orderService.cancel(100L, 1L, "changed mind");

        verify(orderMapper).updateStatus(100L, "CANCELLED", "changed mind");
        verify(productMapper).updateStatus(10L, "ON_SALE");
    }

    @Test
    void whiteBox_completeRejectsAlreadyFinishedOrderBeforeAnyUpdate() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "DONE");
        when(orderMapper.lockById(100L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.complete(100L, 2L));

        verify(orderMapper).lockById(100L);
        verify(orderMapper, never()).updateStatus(100L, "DONE", null);
        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_cancelRejectsAlreadyCancelledOrderBeforeAnyUpdate() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "CANCELLED");
        when(orderMapper.lockById(100L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.cancel(100L, 2L, "again"));

        verify(orderMapper).lockById(100L);
        verify(orderMapper, never()).updateStatus(100L, "CANCELLED", "again");
        verifyNoInteractions(productMapper);
    }

    @Test
    void blackBox_getForUserReturnsParticipantOrder() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "PENDING_CONFIRM");
        when(orderMapper.findById(100L)).thenReturn(order);

        assertEquals(order, orderService.getForUser(100L, 2L));
    }

    @Test
    void whiteBox_createRejectsUnverifiedBuyerBeforeLockingProduct() {
        User buyer = user(2L, "PENDING", "ROLE_USER");

        assertThrows(BusinessException.class, () -> orderService.create(10L, buyer));

        verifyNoInteractions(productMapper, orderMapper);
    }

    @Test
    void whiteBox_createRejectsOwnProductBeforeReservationAndInsert() {
        User buyer = user(2L, "APPROVED", "ROLE_USER");
        Product product = product(10L, 2L, "ON_SALE", "APPROVED");
        when(productMapper.lockById(10L)).thenReturn(product);

        assertThrows(BusinessException.class, () -> orderService.create(10L, buyer));

        verify(productMapper).lockById(10L);
        verify(productMapper, never()).updateStatus(10L, "RESERVED");
        verifyNoInteractions(orderMapper);
    }

    @Test
    void whiteBox_createRejectsUnavailableProductBeforeReservationAndInsert() {
        User buyer = user(2L, "APPROVED", "ROLE_USER");
        Product product = product(10L, 1L, "SOLD", "APPROVED");
        when(productMapper.lockById(10L)).thenReturn(product);

        assertThrows(BusinessException.class, () -> orderService.create(10L, buyer));

        verify(productMapper).lockById(10L);
        verify(productMapper, never()).updateStatus(10L, "RESERVED");
        verifyNoInteractions(orderMapper);
    }

    @Test
    void whiteBox_completeRejectsNonParticipantBeforeAnyUpdate() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "PENDING_CONFIRM");
        when(orderMapper.lockById(100L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.complete(100L, 99L));

        verify(orderMapper).lockById(100L);
        verify(orderMapper, never()).updateStatus(100L, "DONE", null);
        verifyNoInteractions(productMapper);
    }

    @Test
    void whiteBox_getForUserRejectsNonParticipant() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "PENDING_CONFIRM");
        when(orderMapper.findById(100L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.getForUser(100L, 99L));
    }

    @Test
    void whiteBox_cancelRejectsFinishedOrderBeforeAnyUpdate() {
        TradeOrder order = order(100L, 10L, 2L, 1L, "DONE");
        when(orderMapper.lockById(100L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.cancel(100L, 2L, "too late"));

        verify(orderMapper).lockById(100L);
        verify(orderMapper, never()).updateStatus(100L, "CANCELLED", "too late");
        verifyNoInteractions(productMapper);
    }

    private static User user(Long id, String verifyStatus, String role) {
        User user = new User();
        user.setId(id);
        user.setVerifyStatus(verifyStatus);
        user.setRole(role);
        return user;
    }

    private static Product product(Long id, Long sellerId, String status, String auditStatus) {
        Product product = new Product();
        product.setId(id);
        product.setUserId(sellerId);
        product.setStatus(status);
        product.setAuditStatus(auditStatus);
        product.setPrice(new BigDecimal("88.50"));
        return product;
    }

    private static TradeOrder order(Long id, Long productId, Long buyerId, Long sellerId, String status) {
        TradeOrder order = new TradeOrder();
        order.setId(id);
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setStatus(status);
        return order;
    }
}
