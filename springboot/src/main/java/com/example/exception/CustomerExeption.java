package com.example.exception;

/**
 * 自定义异常
 * 运行时报错
 */
public class CustomerExeption extends RuntimeException {
    private String code;
    private String msg;

    public CustomerExeption( String code,String msg) {
        this.code = code;
        this.msg = msg;
    }
//方法重载一下方便使用
    public CustomerExeption( String msg) {
        this.code = "500";
        this.msg = msg;
    }

    public CustomerExeption( ) {}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
