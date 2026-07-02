package com.aitrain.platform.common.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

    @Test
    void fromErrorCode() {
        BusinessException ex = new BusinessException(ErrorCode.LEAD_NOT_FOUND);
        assertThat(ex.getCode()).isEqualTo(ErrorCode.LEAD_NOT_FOUND.getCode());
        assertThat(ex.getMessage()).isEqualTo(ErrorCode.LEAD_NOT_FOUND.getMessage());
    }

    @Test
    void fromErrorCodeWithCustomMessage() {
        BusinessException ex = new BusinessException(ErrorCode.BUSINESS_ERROR, "自定义错误");
        assertThat(ex.getMessage()).isEqualTo("自定义错误");
    }

    @Test
    void fromRawCode() {
        BusinessException ex = new BusinessException(2001, "合规拦截");
        assertThat(ex.getCode()).isEqualTo(2001);
    }
}
