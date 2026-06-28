package com.aitrain.platform.common.core.result;

import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.util.TraceIdUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * 统一 API 返回体。
 *
 * @param <T> 业务数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    private String traceId;
    private long timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ErrorCode.SUCCESS.getCode());
        result.setMessage(ErrorCode.SUCCESS.getMessage());
        result.setData(data);
        result.setTraceId(TraceIdUtils.getTraceId());
        result.setTimestamp(Instant.now().toEpochMilli());
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTraceId(TraceIdUtils.getTraceId());
        result.setTimestamp(Instant.now().toEpochMilli());
        return result;
    }

    public static <T> Result<T> fail(String message) {
        return fail(ErrorCode.BUSINESS_ERROR.getCode(), message);
    }
}
