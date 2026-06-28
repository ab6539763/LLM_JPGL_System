package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.EmploymentStatistics;
import com.aitrain.platform.career.domain.service.EmploymentStatisticsCalculator;
import com.aitrain.platform.career.infrastructure.mapper.EmploymentStatisticsMapper;
import com.aitrain.platform.career.interfaces.dto.EmploymentStatisticsVO;
import com.aitrain.platform.career.interfaces.dto.GenerateStatisticsRequest;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmploymentStatisticsApplicationService {

    private final EmploymentStatisticsMapper statisticsMapper;
    private final EmploymentStatisticsCalculator calculator;

    public List<EmploymentStatisticsVO> list() {
        return statisticsMapper.selectList(new LambdaQueryWrapper<EmploymentStatistics>()
                        .eq(EmploymentStatistics::getTenantId, TenantContext.getTenantId())
                        .eq(EmploymentStatistics::getDeleted, 0)
                        .orderByDesc(EmploymentStatistics::getGeneratedAt))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public EmploymentStatisticsVO generate(GenerateStatisticsRequest request) {
        EmploymentStatisticsCalculator.StatisticsResult result =
                calculator.calculate(request.getStatPeriod());

        EmploymentStatistics stats = statisticsMapper.selectOne(new LambdaQueryWrapper<EmploymentStatistics>()
                .eq(EmploymentStatistics::getTenantId, TenantContext.getTenantId())
                .eq(EmploymentStatistics::getStatPeriod, request.getStatPeriod())
                .eq(EmploymentStatistics::getDeleted, 0)
                .last("LIMIT 1"));

        if (stats == null) {
            stats = new EmploymentStatistics();
            stats.setTenantId(TenantContext.getTenantId());
            stats.setStatPeriod(result.statPeriod());
        }
        stats.setTotalGraduated(result.totalGraduated());
        stats.setTotalEmployed(result.totalEmployed());
        stats.setEmploymentRate(result.employmentRate());
        stats.setStatDefinition(result.statDefinition());
        stats.setDisclaimer(result.disclaimer());
        stats.setGeneratedAt(LocalDateTime.now());

        if (stats.getId() == null) {
            statisticsMapper.insert(stats);
        } else {
            statisticsMapper.updateById(stats);
        }
        return toVO(stats);
    }

    private EmploymentStatisticsVO toVO(EmploymentStatistics stats) {
        EmploymentStatisticsVO vo = new EmploymentStatisticsVO();
        BeanUtils.copyProperties(stats, vo);
        return vo;
    }
}
