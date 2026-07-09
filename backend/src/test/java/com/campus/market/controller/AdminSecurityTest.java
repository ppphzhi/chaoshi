package com.campus.market.controller;

import com.campus.market.config.SecurityConfig;
import com.campus.market.mapper.AnnouncementMapper;
import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.mapper.HomeShowcaseMapper;
import com.campus.market.mapper.ImageRecordMapper;
import com.campus.market.mapper.OrderMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.mapper.ProductMapper;
import com.campus.market.mapper.ReviewMapper;
import com.campus.market.mapper.UserMapper;
import com.campus.market.security.JwtAuthenticationFilter;
import com.campus.market.security.JwtTokenUtil;
import com.campus.market.service.OrderService;
import com.campus.market.service.ProductService;
import com.campus.market.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class AdminSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryMapper categoryMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private OrderMapper orderMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private ReportMapper reportMapper;

    @MockBean
    private AnnouncementMapper announcementMapper;

    @MockBean
    private FavoriteMapper favoriteMapper;

    @MockBean
    private HomeShowcaseMapper homeShowcaseMapper;

    @MockBean
    private ImageRecordMapper imageRecordMapper;

    @MockBean
    private ProductMapper productMapper;

    @MockBean
    private ReviewMapper reviewMapper;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Test
    @WithMockUser(roles = "USER")
    void nonAdminCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/admin/stats"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/admin/products/19/status").param("status", "OFF_SALE"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAccessAdminEndpoints() throws Exception {
        when(orderMapper.monthly()).thenReturn(Collections.emptyList());
        when(orderMapper.hotProducts()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
