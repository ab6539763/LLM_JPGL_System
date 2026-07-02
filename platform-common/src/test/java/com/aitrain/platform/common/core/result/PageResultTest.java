package com.aitrain.platform.common.core.result;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PageResultTest {

    @Test
    void of_createsPageResult() {
        var result = PageResult.of(java.util.List.of("a", "b"), 2, 1, 20);
        assertThat(result.getList()).hasSize(2);
        assertThat(result.getTotal()).isEqualTo(2);
        assertThat(result.getPageNum()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(20);
    }

    @Test
    void empty_returnsEmptyList() {
        var result = PageResult.empty(1, 20);
        assertThat(result.getList()).isEmpty();
        assertThat(result.getTotal()).isZero();
    }
}
