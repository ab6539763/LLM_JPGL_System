package com.aitrain.platform.common.core.exception;

import com.aitrain.platform.common.core.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusinessException() {
        Result<Void> result = handler.handleBusinessException(
                new BusinessException(ErrorCode.LEAD_NOT_FOUND));
        assertThat(result.getCode()).isEqualTo(ErrorCode.LEAD_NOT_FOUND.getCode());
    }

    @Test
    void handleValidationException() throws Exception {
        var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "name", "姓名不能为空"));
        var parameter = new MethodParameter(String.class.getMethod("toString"), -1);
        var ex = new MethodArgumentNotValidException(parameter, bindingResult);

        Result<Void> result = handler.handleValidationException(ex);
        assertThat(result.getCode()).isEqualTo(ErrorCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).contains("姓名不能为空");
    }

    @Test
    void handleBindException() {
        var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "mobile", "手机号格式错误"));
        var ex = new BindException(bindingResult);

        Result<Void> result = handler.handleBindException(ex);
        assertThat(result.getMessage()).contains("手机号格式错误");
    }

    @Test
    void handleException() {
        Result<Void> result = handler.handleException(new RuntimeException("boom"));
        assertThat(result.getCode()).isEqualTo(ErrorCode.INTERNAL_ERROR.getCode());
    }
}
