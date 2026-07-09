package com.campus.market.controller;

import com.campus.market.mapper.AnnouncementMapper;
import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.model.Announcement;
import com.campus.market.model.Category;
import com.campus.market.model.Report;
import com.campus.market.model.RespBean;
import com.campus.market.model.TradeOrder;
import com.campus.market.model.User;
import com.campus.market.exception.BusinessException;
import com.campus.market.service.OrderService;
import com.campus.market.service.ProductService;
import com.campus.market.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {
    @Mock
    private ProductService productService;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private UserService userService;

    @Mock
    private ReportMapper reportMapper;

    @Mock
    private AnnouncementMapper announcementMapper;

    @InjectMocks
    private AdminController adminController;

    @Test
    void usersEndpointReturnsUsers() {
        List<User> users = Collections.singletonList(new User());
        when(userService.list("alice", "APPROVED")).thenReturn(users);

        RespBean<List<User>> result = adminController.users("alice", "APPROVED");

        assertSame(users, result.getData());
    }

    @Test
    void productStatusDelegatesToService() {
        RespBean<Void> result = adminController.productStatus(7L, "OFF_SALE");

        verify(productService).adminChangeStatus(7L, "OFF_SALE");
        assertEquals("操作成功", result.getMsg());
    }

    @Test
    void auditProductDelegatesToService() {
        RespBean<Void> result = adminController.auditProduct(9L, false, "信息不完整");

        verify(productService).audit(9L, false, "信息不完整");
        assertEquals("审核完成", result.getMsg());
    }

    @Test
    void ordersEndpointReturnsOrders() {
        List<TradeOrder> orders = Collections.singletonList(new TradeOrder());
        when(orderService.all()).thenReturn(orders);

        RespBean<List<TradeOrder>> result = adminController.orders();

        assertSame(orders, result.getData());
    }

    @Test
    void reportsEndpointReturnsReports() {
        List<Report> reports = Collections.singletonList(new Report());
        when(reportMapper.all()).thenReturn(reports);

        RespBean<?> result = adminController.reports();

        assertSame(reports, result.getData());
    }

    @Test
    void addCategoryRejectsZeroRowInsert() {
        when(categoryMapper.insert(any(Category.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.addCategory(new Category()));
    }

    @Test
    void updateCategoryRejectsZeroRowUpdate() {
        when(categoryMapper.update(any(Category.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.updateCategory(9L, new Category()));
    }

    @Test
    void deleteCategoryRejectsMissingCategory() {
        when(categoryMapper.delete(9L)).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.deleteCategory(9L));
    }

    @Test
    void addAnnouncementRejectsZeroRowInsert() {
        when(announcementMapper.insert(any(Announcement.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.addAnnouncement(new Announcement()));
    }

    @Test
    void updateAnnouncementRejectsMissingAnnouncement() {
        when(announcementMapper.update(any(Announcement.class))).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.updateAnnouncement(9L, new Announcement()));
    }

    @Test
    void deleteAnnouncementRejectsMissingAnnouncement() {
        when(announcementMapper.delete(9L)).thenReturn(0);

        assertThrows(BusinessException.class, () -> adminController.deleteAnnouncement(9L));
    }

    @Test
    void handleReportTakesProductOffSaleWhenResultRequestsIt() {
        Report report = new Report();
        report.setId(5L);
        report.setTargetId(12L);
        report.setTargetType("PRODUCT");
        when(reportMapper.findById(5L)).thenReturn(report);

        RespBean<Void> result = adminController.handleReport(5L, "DONE", "已核实，举报商品下架处理");

        verify(productService).adminChangeStatus(12L, "OFF_SALE");
        verify(reportMapper).handle(5L, "DONE", "已核实，举报商品下架处理");
        assertEquals("处理成功", result.getMsg());
    }

    @Test
    void handleReportSkipsOffSaleWhenResultDoesNotRequestIt() {
        Report report = new Report();
        report.setId(5L);
        report.setTargetId(12L);
        report.setTargetType("PRODUCT");
        when(reportMapper.findById(5L)).thenReturn(report);

        adminController.handleReport(5L, "DONE", "举报不成立，不予处理");

        verify(productService, never()).adminChangeStatus(12L, "OFF_SALE");
        verify(reportMapper).handle(5L, "DONE", "举报不成立，不予处理");
    }

    @Test
    void handleReportRejectsInvalidStatusBeforeLookup() {
        assertThrows(BusinessException.class, () -> adminController.handleReport(5L, "PENDING", "已核实，举报商品下架处理"));

        verifyNoInteractions(reportMapper, productService);
    }

    @Test
    void handleReportRejectsBlankResultBeforeLookup() {
        assertThrows(BusinessException.class, () -> adminController.handleReport(5L, "DONE", " "));

        verifyNoInteractions(reportMapper, productService);
    }

    @Test
    void announcementsEndpointReturnsAnnouncements() {
        List<Announcement> announcements = Collections.singletonList(new Announcement());
        when(announcementMapper.all()).thenReturn(announcements);

        RespBean<List<Announcement>> result = adminController.announcements();

        assertSame(announcements, result.getData());
    }
}
