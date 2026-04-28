package com.vickllny.zz.app.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 统一错误码定义。
 */
@Getter
public enum ErrorCode {

    TOO_MANY_REQUESTS("TOO_MANY_REQUESTS", HttpStatus.TOO_MANY_REQUESTS, "请求过于频繁，请稍后再试"),
    CAPTCHA_REQUIRED("CAPTCHA_REQUIRED", HttpStatus.BAD_REQUEST, "请先完成图形验证码校验"),
    CAPTCHA_INVALID("CAPTCHA_INVALID", HttpStatus.BAD_REQUEST, "图形验证码错误或已失效"),
    SMS_CODE_INVALID("SMS_CODE_INVALID", HttpStatus.BAD_REQUEST, "短信验证码错误或已失效"),
    SMS_CODE_EXPIRED("SMS_CODE_EXPIRED", HttpStatus.BAD_REQUEST, "短信验证码错误或已失效"),
    LOGIN_LOCKED("LOGIN_LOCKED", HttpStatus.TOO_MANY_REQUESTS, "登录失败次数过多，请稍后再试"),
    BLACKLISTED("BLACKLISTED", HttpStatus.FORBIDDEN, "请求存在风险，暂时无法处理"),
    INVALID_PHONE("INVALID_PHONE", HttpStatus.BAD_REQUEST, "手机号格式不正确"),
    UNAUTHORIZED("UNAUTHORIZED", HttpStatus.UNAUTHORIZED, "未登录或登录已失效"),
    INTERNAL_ERROR("INTERNAL_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, "系统异常"),
    USER_NOT_FOUND("USER_NOT_FOUND", HttpStatus.NOT_FOUND, "用户不存在"),
    USER_DISABLED("USER_DISABLED", HttpStatus.FORBIDDEN, "用户已被禁用"),
    LICENSE_OCR_QUOTA_EXCEEDED("LICENSE_OCR_QUOTA_EXCEEDED", HttpStatus.BAD_REQUEST, "今日识别额度已用完"),
    LICENSE_OCR_TASK_NOT_FOUND("LICENSE_OCR_TASK_NOT_FOUND", HttpStatus.NOT_FOUND, "识别任务不存在"),
    LICENSE_OCR_TASK_INVALID_STATUS("LICENSE_OCR_TASK_INVALID_STATUS", HttpStatus.BAD_REQUEST, "当前任务状态不允许操作"),
    LICENSE_OCR_FILE_HASH_MISMATCH("LICENSE_OCR_FILE_HASH_MISMATCH", HttpStatus.BAD_REQUEST, "文件校验失败"),
    LICENSE_OCR_FILE_TYPE_INVALID("LICENSE_OCR_FILE_TYPE_INVALID", HttpStatus.BAD_REQUEST, "文件类型不支持"),
    LICENSE_OCR_FILE_TOO_LARGE("LICENSE_OCR_FILE_TOO_LARGE", HttpStatus.BAD_REQUEST, "文件过大"),
    LICENSE_OCR_PROCESSING("LICENSE_OCR_PROCESSING", HttpStatus.BAD_REQUEST, "识别处理中"),
    LICENSE_OCR_FAILED("LICENSE_OCR_FAILED", HttpStatus.BAD_REQUEST, "识别失败"),
    LICENSE_SHOP_NOT_FOUND("LICENSE_SHOP_NOT_FOUND", HttpStatus.NOT_FOUND, "店铺不存在"),
    LICENSE_PERMISSION_DENIED("LICENSE_PERMISSION_DENIED", HttpStatus.FORBIDDEN, "无权限操作该资源");

    private final String code;
    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus httpStatus, String defaultMessage) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }
}
