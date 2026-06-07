package com.dbex.LifeSkillSystem.exception;

import com.dbex.LifeSkillSystem.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 用于统一捕获控制器抛出的异常，并以统一的 Result 格式返回给前端
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 捕获非法参数异常 (HTTP 400)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("参数校验异常: ", e);
        return Result.error(400, e.getMessage());
    }

    /**
     * 捕获运行时异常 (HTTP 500)
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("系统运行时异常: ", e);
        return Result.error(500, e.getMessage());
    }

    /**
     * 捕获通用异常 (HTTP 500)
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统未知异常: ", e);
        return Result.error(500, "服务器内部错误: " + e.getMessage());
    }
}
