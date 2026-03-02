package com.example.exception;

import com.example.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局的异常捕获器
 */
@ControllerAdvice("com.example.controller")
public class GlobalExceptionHanler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHanler.class);

    @ExceptionHandler(Exception.class)
    @ResponseBody//将result对象转换成josn格式
    public Result error(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常");
    }

    @ExceptionHandler(CustomerExeption.class)
    @ResponseBody//将result对象转换成josn格式
    public Result Error(CustomerExeption e) {
        log.error("自定义异常", e);
        return Result.error(e.getCode(), e.getMsg());
    }
}