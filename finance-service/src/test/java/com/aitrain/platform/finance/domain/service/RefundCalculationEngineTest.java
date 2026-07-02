package com.aitrain.platform.finance.domain.service;

import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.RefundPolicy;
import com.aitrain.platform.finance.interfaces.dto.RefundCalculationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class RefundCalculationEngineTest {

    private RefundCalculationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RefundCalculationEngine(new ObjectMapper());
    }

    @Test
    void calculate_coolingOffFullRefund() {
        RefundPolicy policy = new RefundPolicy();
        policy.setId(1L);
        policy.setPolicyType("BY_STAGE");
        policy.setRulesJson("""
                {"coolingOffDays":7,"coolingOffFullRefund":true,"deductionFee":500,
                 "stages":[{"maxLessonPercent":25,"refundRatio":0.75}]}
                """);

        EscrowAccount account = new EscrowAccount();
        account.setTotalPrepaid(new BigDecimal("19800"));
        account.setTotalRecognized(BigDecimal.ZERO);
        account.setRefundableBalance(new BigDecimal("19800"));

        RefundCalculationResult result = engine.calculate(policy, account, 0, 48,
                LocalDateTime.now().minusDays(3));

        assertThat(result.isCoolingOffApplied()).isTrue();
        assertThat(result.getFinalRefund()).isEqualByComparingTo("19800");
    }

    @Test
    void calculate_twoLessonsConsumed_stageRefund() {
        RefundPolicy policy = new RefundPolicy();
        policy.setId(1L);
        policy.setPolicyType("BY_STAGE");
        policy.setRulesJson("""
                {"coolingOffDays":7,"coolingOffFullRefund":true,"deductionFee":500,
                 "stages":[
                   {"maxLessonPercent":25,"refundRatio":0.75},
                   {"maxLessonPercent":50,"refundRatio":0.50},
                   {"maxLessonPercent":100,"refundRatio":0.00}
                 ]}
                """);

        EscrowAccount account = new EscrowAccount();
        account.setTotalPrepaid(new BigDecimal("19800"));
        account.setTotalRecognized(new BigDecimal("825.00"));
        account.setRefundableBalance(new BigDecimal("18975.00"));

        // TC-COMP-002: 2 lessons out of 48 ≈ 4.2% → 75% stage refund
        RefundCalculationResult result = engine.calculate(policy, account, 2, 48,
                LocalDateTime.now().minusDays(30));

        assertThat(result.isCoolingOffApplied()).isFalse();
        assertThat(result.getConsumedLessonPercent()).isLessThanOrEqualTo(25);
        assertThat(result.getGrossRefund()).isEqualByComparingTo("14850.00");
        assertThat(result.getFinalRefund()).isEqualByComparingTo("14350.00");
    }

    @Test
    void calculate_byStage_afterCoolingOff() {
        RefundPolicy policy = new RefundPolicy();
        policy.setId(1L);
        policy.setPolicyType("BY_STAGE");
        policy.setRulesJson("""
                {"coolingOffDays":7,"coolingOffFullRefund":true,"deductionFee":500,
                 "stages":[
                   {"maxLessonPercent":25,"refundRatio":0.75},
                   {"maxLessonPercent":50,"refundRatio":0.50},
                   {"maxLessonPercent":100,"refundRatio":0.00}
                 ]}
                """);

        EscrowAccount account = new EscrowAccount();
        account.setTotalPrepaid(new BigDecimal("19800"));
        account.setTotalRecognized(new BigDecimal("412.50"));
        account.setRefundableBalance(new BigDecimal("19387.50"));

        // 5 lessons consumed out of 48 ≈ 10.4% → 75% refund ratio
        RefundCalculationResult result = engine.calculate(policy, account, 5, 48,
                LocalDateTime.now().minusDays(30));

        assertThat(result.isCoolingOffApplied()).isFalse();
        assertThat(result.getGrossRefund()).isEqualByComparingTo("14850.00");
        assertThat(result.getFinalRefund()).isEqualByComparingTo("14350.00");
    }

    @Test
    void calculate_capsAtRefundableBalance() {
        RefundPolicy policy = new RefundPolicy();
        policy.setId(1L);
        policy.setPolicyType("BY_LESSON");
        policy.setRulesJson("{\"deductionFee\":0}");

        EscrowAccount account = new EscrowAccount();
        account.setTotalPrepaid(new BigDecimal("10000"));
        account.setTotalRecognized(new BigDecimal("9000"));
        account.setRefundableBalance(new BigDecimal("1000"));

        RefundCalculationResult result = engine.calculate(policy, account, 2, 10,
                LocalDateTime.now().minusDays(30));

        assertThat(result.getFinalRefund()).isLessThanOrEqualTo(new BigDecimal("1000"));
    }
}
