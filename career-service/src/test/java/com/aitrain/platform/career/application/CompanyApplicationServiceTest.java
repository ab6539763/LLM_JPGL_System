package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.Company;
import com.aitrain.platform.career.infrastructure.mapper.CompanyMapper;
import com.aitrain.platform.career.interfaces.dto.CreateCompanyRequest;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyApplicationServiceTest {

    @Mock
    private CompanyMapper companyMapper;

    @InjectMocks
    private CompanyApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listCompanies_returnsList() {
        Company company = new Company();
        company.setCompanyName("科技公司");
        when(companyMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(company));

        assertThat(service.listCompanies()).hasSize(1);
    }

    @Test
    void create_insertsCompany() {
        when(companyMapper.insert(any(Company.class))).thenAnswer(inv -> {
            Company c = inv.getArgument(0);
            c.setId(1L);
            return 1;
        });

        CreateCompanyRequest request = new CreateCompanyRequest();
        request.setCompanyName("新公司");
        request.setIndustry("互联网");

        assertThat(service.create(request).getCompanyName()).isEqualTo("新公司");
    }
}
