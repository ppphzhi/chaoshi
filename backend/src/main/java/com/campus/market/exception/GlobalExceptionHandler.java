package com.campus.market.exception;

import com.campus.market.model.RespBean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public RespBean<Void> business(BusinessException e) {
        return RespBean.error(e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public RespBean<Void> duplicate() {
        return RespBean.error("数据已存在，请勿重复提交");
    }

    @ExceptionHandler(Exception.class)
    public RespBean<Void> exception(Exception e) {
        return RespBean.error(e.getMessage());
    }
}
