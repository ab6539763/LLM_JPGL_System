package com.aitrain.platform.finance.domain.service;

import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.RefundPolicy;
import com.aitrain.platform.finance.interfaces.dto.RefundCalculationResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 退费规则引擎：BY_LESSON / BY_RATIO / BY_STAGE + 冷静期。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundCalculationEngine {

    private final ObjectMapper objectMapper;

    public RefundCalculationResult calculate(RefundPolicy policy, EscrowAccount account,
                                           int consumedLessons, int totalLessons,
                                           LocalDateTime enrolledAt) {
        RefundCalculationResult result = new RefundCalculationResult();
        result.setPolicyId(policy.getId());
        result.setPolicyType(policy.getPolicyType());
        result.setTotalPrepaid(account.getTotalPrepaid());
        result.setTotalRecognized(account.getTotalRecognized());
        result.setRefundableBalance(account.getRefundableBalance());

        try {
            JsonNode rules = objectMapper.readTree(policy.getRulesJson());
            int coolingOffDays = rules.path("coolingOffDays").asInt(7);
            boolean coolingOffFullRefund = rules.path("coolingOffFullRefund").asBoolean(true);
            BigDecimal deductionFee = rules.has("deductionFee")
                    ? rules.get("deductionFee").decimalValue() : BigDecimal.ZERO;

            if (coolingOffFullRefund && enrolledAt != null
                    && ChronoUnit.DAYS.between(enrolledAt.toLocalDate(), LocalDate.now()) <= coolingOffDays) {
                result.setCoolingOffApplied(true);
                result.setGrossRefund(account.getRefundableBalance());
                result.setDeductionFee(BigDecimal.ZERO);
                result.setFinalRefund(account.getRefundableBalance());
                return capAtRefundable(result);
            }

            result.setCoolingOffApplied(false);
            int lessonPercent = totalLessons > 0
                    ? (int) Math.ceil(consumedLessons * 100.0 / totalLessons) : 0;
            result.setConsumedLessonPercent(lessonPercent);

            BigDecimal grossRefund = switch (policy.getPolicyType()) {
                case "BY_LESSON" -> calculateByLesson(account, consumedLessons, totalLessons);
                case "BY_RATIO" -> calculateByRatio(account, consumedLessons, totalLessons);
                case "BY_STAGE" -> calculateByStage(account, rules, lessonPercent, result);
                default -> account.getRefundableBalance();
            };

            result.setGrossRefund(grossRefund);
            result.setDeductionFee(deductionFee);
            result.setFinalRefund(grossRefund.subtract(deductionFee).max(BigDecimal.ZERO));
            return capAtRefundable(result);
        } catch (Exception e) {
            log.error("退费计算失败", e);
            result.setFinalRefund(account.getRefundableBalance());
            return result;
        }
    }

    private BigDecimal calculateByLesson(EscrowAccount account, int consumed, int total) {
        if (total <= 0) {
            return account.getRefundableBalance();
        }
        BigDecimal unitPrice = account.getTotalPrepaid()
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        int remaining = Math.max(0, total - consumed);
        return unitPrice.multiply(BigDecimal.valueOf(remaining));
    }

    private BigDecimal calculateByRatio(EscrowAccount account, int consumed, int total) {
        if (total <= 0) {
            return account.getRefundableBalance();
        }
        double remainingRatio = (total - consumed) * 1.0 / total;
        return account.getTotalPrepaid()
                .multiply(BigDecimal.valueOf(remainingRatio))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateByStage(EscrowAccount account, JsonNode rules,
                                        int lessonPercent, RefundCalculationResult result) {
        JsonNode stages = rules.path("stages");
        double ratio = 0.0;
        if (stages.isArray()) {
            ratio = stages.findValues("maxLessonPercent").stream()
                    .map(JsonNode::asInt)
                    .sorted()
                    .filter(p -> lessonPercent <= p)
                    .findFirst()
                    .flatMap(p -> {
                        for (JsonNode stage : stages) {
                            if (stage.path("maxLessonPercent").asInt() == p) {
                                return java.util.Optional.of(stage.path("refundRatio").asDouble());
                            }
                        }
                        return java.util.Optional.empty();
                    })
                    .orElseGet(() -> {
                        double lastRatio = 0.0;
                        for (JsonNode stage : stages) {
                            lastRatio = stage.path("refundRatio").asDouble();
                        }
                        return lastRatio;
                    });
        }
        result.setStageRefundRatio(BigDecimal.valueOf(ratio));
        return account.getTotalPrepaid()
                .multiply(BigDecimal.valueOf(ratio))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private RefundCalculationResult capAtRefundable(RefundCalculationResult result) {
        if (result.getFinalRefund().compareTo(result.getRefundableBalance()) > 0) {
            result.setFinalRefund(result.getRefundableBalance());
        }
        return result;
    }
}
