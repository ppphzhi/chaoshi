package com.campus.market.controller;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.mapper.ReviewMapper;
import com.campus.market.model.LoginUser;
import com.campus.market.model.Report;
import com.campus.market.model.Review;
import com.campus.market.model.TradeOrder;
import com.campus.market.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewReportControllerTest {
    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ReportMapper reportMapper;

    @InjectMocks
    private ReviewController reviewController;

    @InjectMocks
    private ReportController reportController;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void reviewCreateRejectsIncompletePayloadBeforeDatabaseCall() {
        assertThrows(BusinessException.class, () -> reviewController.create(new Review()));

        verifyNoInteractions(reviewMapper, orderMapper);
    }

    @Test
    void reviewCreatePersistsValidatedReviewWithCounterpartyFromCompletedOrder() {
        authenticate(7L);
        TradeOrder order = order(11L, 7L, 22L, "DONE");
        when(orderMapper.findById(11L)).thenReturn(order);

        Review review = new Review();
        review.setOrderId(11L);
        review.setToUserId(999L);
        review.setRating(5);
        review.setContent("good");

        reviewController.create(review);

        assertEquals(7L, review.getFromUserId());
        assertEquals(22L, review.getToUserId());
        verify(orderMapper).findById(11L);
        verify(reviewMapper).insert(review);
    }

    @Test
    void reviewCreateRejectsPendingOrForeignOrderBeforeDatabaseCall() {
        authenticate(7L);
        TradeOrder order = order(11L, 99L, 22L, "PENDING_CONFIRM");
        when(orderMapper.findById(11L)).thenReturn(order);

        Review review = new Review();
        review.setOrderId(11L);
        review.setToUserId(22L);
        review.setRating(5);
        review.setContent("good");

        assertThrows(BusinessException.class, () -> reviewController.create(review));

        verify(orderMapper).findById(11L);
        verifyNoInteractions(reviewMapper);
    }

    @Test
    void reviewReplyRejectsBlankReplyBeforeDatabaseCall() {
        assertThrows(BusinessException.class, () -> reviewController.reply(9L, " "));

        verifyNoInteractions(reviewMapper, orderMapper);
    }

    @Test
    void reviewReplyPersistsValidatedReplyWithCurrentUser() {
        authenticate(7L);
        when(reviewMapper.reply(9L, 7L, "reply ok")).thenReturn(1);

        reviewController.reply(9L, "reply ok");

        verify(reviewMapper).reply(9L, 7L, "reply ok");
    }

    @Test
    void reviewReplyRejectsMissingOrUnauthorizedTarget() {
        authenticate(7L);
        when(reviewMapper.reply(9L, 7L, "reply ok")).thenReturn(0);

        assertThrows(BusinessException.class, () -> reviewController.reply(9L, "reply ok"));
    }

    @Test
    void reportCreateRejectsIncompletePayloadBeforeDatabaseCall() {
        assertThrows(BusinessException.class, () -> reportController.create(new Report()));

        verifyNoInteractions(reportMapper);
    }

    @Test
    void reportCreateRejectsUnsupportedTargetTypeBeforeDatabaseCall() {
        Report report = new Report();
        report.setTargetId(88L);
        report.setTargetType("USER");
        report.setType(allowedReportType());
        report.setContent("spam");

        assertThrows(BusinessException.class, () -> reportController.create(report));

        verifyNoInteractions(reportMapper);
    }

    @Test
    void reportCreatePersistsValidatedReportWithCurrentUser() {
        authenticate(7L);
        Report report = new Report();
        report.setTargetId(88L);
        report.setTargetType("PRODUCT");
        report.setType(allowedReportType());
        report.setContent("spam");

        reportController.create(report);

        assertEquals(7L, report.getUserId());
        verify(reportMapper).insert(report);
    }

    private static void authenticate(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setRole("ROLE_USER");
        LoginUser loginUser = new LoginUser(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));
    }

    private static TradeOrder order(Long id, Long buyerId, Long sellerId, String status) {
        TradeOrder order = new TradeOrder();
        order.setId(id);
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setStatus(status);
        return order;
    }

    private static String allowedReportType() {
        try {
            Field field = ReportController.class.getDeclaredField("ALLOWED_REPORT_TYPES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> values = (Set<String>) field.get(null);
            return values.iterator().next();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
