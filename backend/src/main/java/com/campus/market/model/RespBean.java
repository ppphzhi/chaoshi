package com.campus.market.model;

public class RespBean<T> {
    private Integer status;
    private String msg;
    private T data;

    public RespBean() {
    }

    public RespBean(Integer status, String msg, T data) {
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    public static <T> RespBean<T> ok(String msg, T data) {
        return new RespBean<>(200, msg, data);
    }

    public static <T> RespBean<T> ok(String msg) {
        return new RespBean<>(200, msg, null);
    }

    public static <T> RespBean<T> error(String msg) {
        return new RespBean<>(500, msg, null);
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
