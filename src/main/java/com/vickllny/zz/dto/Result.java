package com.vickllny.zz.dto;


import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 统一接口返回结构。
 */
public class Result<T> {

    public static final String OK = "0";

    public static final String ERROR = "INTERNAL_ERROR";

    protected T data;

    protected String code;

    protected String message;


    public Result(){}

    public Result(final T data) {
        this.data = data;
    }

    public Result(final T data, final String code) {
        this.data = data;
        this.code = code;
    }

    public Result(final T data, final String code, final String message) {
        this.data = data;
        this.code = code;
        this.message = message;
    }

    public Result(final String code, final String message) {
        this.code = code;
        this.message = message;
    }

    public static <T> Result<T> ok(final T data){
        return new Result<>(data, OK, "success");
    }

    public static <T> Result<T> ok(){
        return new Result<>(null, OK, "success");
    }

    public static <T> Result<T> error(final String message){
        return error(ERROR, message);
    }

    public static <T> Result<T> error(final String code, final String message){
        return new Result<>(code, message);
    }

    public T getData() {
        return data;
    }

    public Result<T>  setData(final T data) {
        this.data = data;
        return this;
    }

    public String getCode() {
        return code;
    }

    public void setCode(final String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public Result<T> setMessage(final String message) {
        this.message = message;
        return this;
    }

    @JsonIgnore
    public boolean success() {
        return OK.equals(code);
    }
}
