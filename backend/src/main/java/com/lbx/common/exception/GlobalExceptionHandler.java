package com.lbx.common.exception;

import com.lbx.common.result.Result;
import com.lbx.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常拦截 [URI: {}] - 异常原因: {}", request.getRequestURI(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMsg = new StringBuilder();

        // 拼接所有字段的校验错误信息
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMsg.append(fieldError.getDefaultMessage()).append("; ");
        }

        log.warn("参数校验异常拦截 [URI: {}] - 异常原因: {}", request.getRequestURI(), errorMsg.toString());
        // 返回 PARAM_ERROR (400) 状态码和拼接好的错误信息
        return Result.error(ResultCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }

    /**
     * 处理单个参数校验异常 (ConstraintViolationException)
     * 场景: 当前端传递的单个参数 (Query参数或路径参数) 无法通过类上的 @Validated 校验时 , 会抛出此异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        StringBuilder errorMsg = new StringBuilder();

        // 拼接所有参数的校验错误信息
        for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
            errorMsg.append(violation.getMessage()).append("; ");
        }

        log.warn("单个参数校验异常拦截 [URI: {}] - 异常原因: {}", request.getRequestURI(), errorMsg.toString());
        // 返回 PARAM_ERROR (400) 状态码和拼接好的错误信息
        return Result.error(ResultCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }

    /**
     * 处理静态资源未找到异常 (如浏览器自动请求 /favicon.ico)
     * 属于正常 404 场景，降级为 DEBUG 日志，避免控制台刷屏 ERROR
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFoundException(NoResourceFoundException e, HttpServletRequest request) {
        log.debug("静态资源未找到 [URI: {}]", request.getRequestURI());
        return Result.error(404, "请求的静态资源不存在");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统未知异常拦截 [URI: {}]", request.getRequestURI(), e);
        return Result.error(ResultCode.ERROR);
    }
}