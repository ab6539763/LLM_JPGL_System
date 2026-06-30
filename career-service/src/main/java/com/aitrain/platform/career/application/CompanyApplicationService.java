package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.Company;
import com.aitrain.platform.career.infrastructure.mapper.CompanyMapper;
import com.aitrain.platform.career.interfaces.dto.CompanyVO;
import com.aitrain.platform.career.interfaces.dto.CreateCompanyRequest;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyApplicationService {

    private final CompanyMapper companyMapper;

    public List<CompanyVO> listCompanies() {
        return companyMapper.selectList(new LambdaQueryWrapper<Company>()
                        .eq(Company::getTenantId, TenantContext.getTenantId())
                        .eq(Company::getDeleted, 0)
                        .orderByDesc(Company::getCreatedAt))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public CompanyVO create(CreateCompanyRequest request) {
        Company company = new Company();
        company.setTenantId(TenantContext.getTenantId());
        company.setCompanyName(request.getCompanyName());
        company.setIndustry(request.getIndustry());
        company.setContactPerson(request.getContactPerson());
        company.setContactPhone(request.getContactPhone());
        company.setStatus(1);
        companyMapper.insert(company);
        return toVO(company);
    }

    private CompanyVO toVO(Company company) {
        CompanyVO vo = new CompanyVO();
        BeanUtils.copyProperties(company, vo);
        return vo;
    }
}
