package com.aitrain.platform.career.domain.service;

import com.aitrain.platform.career.domain.entity.EmploymentRecord;
import com.aitrain.platform.career.infrastructure.mapper.EmploymentRecordMapper;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class EmploymentStatisticsCalculator {

    private final JdbcTemplate jdbcTemplate;
    private final EmploymentRecordMapper employmentRecordMapper;

    public StatisticsResult calculate(String statPeriod) {
        Long tenantId = TenantContext.getTenantId();

        Integer graduated = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM student.student
                WHERE tenant_id = ? AND enrollment_status = 'COMPLETED' AND deleted = 0
                """, Integer.class, tenantId);

        Long employed = employmentRecordMapper.selectCount(new LambdaQueryWrapper<EmploymentRecord>()
                .eq(EmploymentRecord::getTenantId, tenantId)
                .eq(EmploymentRecord::getVerified, true)
                .eq(EmploymentRecord::getDeleted, 0)
                .ne(EmploymentRecord::getEmploymentType, "INTERN"));

        int gradCount = graduated != null ? graduated : 0;
        int empCount = employed != null ? employed.intValue() : 0;
        BigDecimal rate = gradCount > 0
                ? BigDecimal.valueOf(empCount).divide(BigDecimal.valueOf(gradCount), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        String definition = "统计口径：结业学员中已核实全职/合同就业人数占比（不含实习）";
        String disclaimer = "以上就业数据仅为本机构跟踪统计结果，不代表对未来就业的承诺。"
                + "学员就业受个人能力、市场环境等多因素影响，本机构不保证任何学员的就业结果或薪资水平。";

        return new StatisticsResult(statPeriod, gradCount, empCount, rate, definition, disclaimer);
    }

    public record StatisticsResult(String statPeriod, int totalGraduated, int totalEmployed,
                                   BigDecimal employmentRate, String statDefinition, String disclaimer) {}
}
