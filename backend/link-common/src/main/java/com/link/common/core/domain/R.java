package com.link.common.core.domain;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应结果
 */
@Data
@Accessors(chain = true)
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final int SUCCESS_CODE = 200;
    public static final int FAIL_CODE = 500;

    private int code;
    private String msg;
    private T data;

    public static <T> R<T> ok() {
        return new R<T>().setCode(SUCCESS_CODE).setMsg("操作成功");
    }

    public static <T> R<T> ok(T data) {
        return new R<T>().setCode(SUCCESS_CODE).setMsg("操作成功").setData(data);
    }

    public static <T> R<T> ok(String msg, T data) {
        return new R<T>().setCode(SUCCESS_CODE).setMsg(msg).setData(data);
    }

    public static <T> R<T> fail() {
        return new R<T>().setCode(FAIL_CODE).setMsg("操作失败");
    }

    public static <T> R<T> fail(String msg) {
        return new R<T>().setCode(FAIL_CODE).setMsg(msg);
    }

    public static <T> R<T> fail(int code, String msg) {
        return new R<T>().setCode(code).setMsg(msg);
    }

    public boolean isSuccess() {
        return SUCCESS_CODE == this.code;
    }
}
