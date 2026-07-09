package com.campus.market.exception;

import com.campus.market.model.RespBean;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.multipart.MultipartException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void authenticationErrorsReturnFriendlyLoginMessage() {
        RespBean<Void> result = handler.authentication(new BadCredentialsException("Bad credentials"));

        assertEquals(Integer.valueOf(500), result.getStatus());
        assertEquals("登录失败，请检查账号密码", result.getMsg());
    }

    @Test
    void duplicateKeyErrorsReturnFriendlyMessage() {
        RespBean<Void> result = handler.duplicate();

        assertEquals(Integer.valueOf(500), result.getStatus());
        assertEquals("数据已存在，请勿重复提交", result.getMsg());
    }

    @Test
    void accessDeniedReturnsForbiddenStatus() {
        ResponseEntity<RespBean<Void>> result = handler.accessDenied(new AccessDeniedException("denied"));

        assertEquals(HttpStatus.FORBIDDEN, result.getStatusCode());
        assertEquals(Integer.valueOf(403), result.getBody().getStatus());
        assertEquals("无权限访问", result.getBody().getMsg());
    }

    @Test
    void multipartErrorsReturnFriendlyUploadMessage() {
        RespBean<Void> result = handler.multipart(new MultipartException("missing file"));

        assertEquals(Integer.valueOf(500), result.getStatus());
        assertEquals("Please choose an image file", result.getMsg());
    }

    @Test
    void genericErrorsAreSanitized() {
        RespBean<Void> result = handler.exception(new RuntimeException("secret internal detail"));

        assertEquals(Integer.valueOf(500), result.getStatus());
        assertEquals("系统异常，请稍后重试", result.getMsg());
    }
}
