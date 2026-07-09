package com.campus.market.controller;

import com.campus.market.service.ImageStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.URL;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ImageControllerTest {
    @Test
    void viewRedirectsToSignedOssUrl() throws Exception {
        ImageStorageService imageStorageService = mock(ImageStorageService.class);
        when(imageStorageService.signedUrl("student/A0001/goods/pending/demo.png"))
                .thenReturn(new URL("http://example.com/demo.png"));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ImageController(imageStorageService)).build();

        mockMvc.perform(get("/images/view").param("objectName", "student/A0001/goods/pending/demo.png"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://example.com/demo.png"));
    }
}
