package com.campus.market.exception;

import com.campus.market.model.RespBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public RespBean<Void> business(BusinessException e) {
        return RespBean.error(e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public RespBean<Void> duplicate() {
        return RespBean.error("数据已存在，请勿重复提交");
    }

    @ExceptionHandler(AuthenticationException.class)
    public RespBean<Void> authentication(AuthenticationException e) {
        return RespBean.error("登录失败，请检查账号密码");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<RespBean<Void>> accessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new RespBean<>(403, "无权限访问", null));
    }

    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
    public RespBean<Void> multipart(Exception e) {
        return RespBean.error("Please choose an image file");
    }

    @ExceptionHandler(Exception.class)
    public RespBean<Void> exception(Exception e) {
        log.error("Unhandled exception", e);
        return RespBean.error("系统异常，请稍后重试");
    }
}
