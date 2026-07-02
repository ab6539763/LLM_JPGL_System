package com.aitrain.platform.common.core.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ResultTest {

    @Test
    void successShouldReturnCodeZero() {
        Result<String> result = Result.success("ok");
        assertEquals(0, result.getCode());
        assertEquals("ok", result.getData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    void failShouldReturnErrorCode() {
        Result<Void> result = Result.fail(1000, "业务错误");
        assertEquals(1000, result.getCode());
        assertEquals("业务错误", result.getMessage());
    }
}
