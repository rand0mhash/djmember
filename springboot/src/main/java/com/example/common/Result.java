package com.example.common;

public class Result {

    private String code;//作为前端判断请求成功的依据
    private Object data;//前端请求的数据
    private String msg;//返回错误信息

    public static Result success(Object data) {//静态显示成功请求
        Result result = new Result();
        result.setCode("200");
        result.setData(data);
        result.setMsg("请求成功");
        return result;
    }
    public static Result success() {//静态显示成功请求
        Result result = new Result();
        result.setCode("200");
        result.setMsg("请求成功");
        return result;
    }
    public static Result error(String msg) {//静态显示错误请求
        Result result = new Result();
        result.setCode("500");
        result.setMsg(msg);
        return result;
    }
    public static Result error(String code,String msg) {//静态显示错误请求
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
