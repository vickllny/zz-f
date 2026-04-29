package com.vickllny.zz.exception;

import com.vickllny.zz.dto.Result;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
                                                     HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .findFirst()
            .orElse("参数校验失败");
        log.error("参数异常", exception);
        return Result.error(resolveValidationCode(message).getCode(), message);
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException exception, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .findFirst()
            .orElse("参数校验失败");
        log.error("参数异常", exception);
        return Result.error(resolveValidationCode(message).getCode(), message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException exception,
                                                  HttpServletResponse response) {
        log.error("参数", exception);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        String message = exception.getConstraintViolations()
            .stream()
            .map(item -> item.getMessage())
            .collect(Collectors.joining("; "));
        return Result.error(resolveValidationCode(message).getCode(), message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
                                                     HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        log.error("参数异常", exception);
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), "请求体格式错误");
    }

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException exception, HttpServletResponse response) {
        response.setStatus(exception.getErrorCode().getHttpStatus().value());
        log.error("业务", exception);
        return Result.error(exception.getErrorCode().getCode(), exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception exception, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        log.error("系统异常", exception);
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getDefaultMessage());
    }

    private ErrorCode resolveValidationCode(String message) {
        if (message == null) {
            return ErrorCode.INTERNAL_ERROR;
        }
        if (message.contains("手机号")) {
            return ErrorCode.INVALID_PHONE;
        }
        if (message.contains("captcha")) {
            return ErrorCode.CAPTCHA_REQUIRED;
        }
        return ErrorCode.INTERNAL_ERROR;
    }
}
