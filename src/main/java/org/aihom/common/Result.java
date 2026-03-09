package org.aihom.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果封装
 *
 * @author AIHOM
 */
@Data
@Schema(description = "统一响应结果")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "响应码", example = "200")
    private Integer code;

    @Schema(description = "响应消息", example = "操作成功")
    private String message;

    @Schema(description = "响应数据")
    private T result;

    @Schema(description = "是否成功", example = "true")
    private Boolean success;

    public Result() {
    }

    public Result(Integer code, String message, Boolean success) {
        this.code = code;
        this.message = message;
        this.success = success;
    }

    public Result(Integer code, String message, T result, Boolean success) {
        this.code = code;
        this.message = message;
        this.result = result;
        this.success = success;
    }

    public static <T> Result<T> ok() {
        return new Result<>(200, "操作成功", true);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data, true);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(200, message, data, true);
    }

    public static <T> Result<T> error() {
        return new Result<>(500, "操作失败", false);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, false);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, false);
    }

    public Result<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    public Result<T> setResult(T result) {
        this.result = result;
        return this;
    }
}
