package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.Campus;
import com.aitrain.platform.auth.domain.entity.SysRole;
import com.aitrain.platform.auth.infrastructure.mapper.CampusMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysRoleMapper;
import com.aitrain.platform.auth.interfaces.dto.CampusVO;
import com.aitrain.platform.auth.interfaces.dto.CreateCampusRequest;
import com.aitrain.platform.auth.interfaces.dto.RoleVO;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 校区与角色应用服务。
 */
@Service
@RequiredArgsConstructor
public class OrgApplicationService {

    private final CampusMapper campusMapper;
    private final SysRoleMapper sysRoleMapper;

    public List<CampusVO> listCampuses() {
        return campusMapper.selectList(new LambdaQueryWrapper<Campus>()
                        .eq(Campus::getTenantId, TenantContext.getTenantId())
                        .eq(Campus::getDeleted, 0)
                        .orderByAsc(Campus::getCampusCode))
                .stream().map(this::toCampusVO).collect(Collectors.toList());
    }

    @Transactional
    public CampusVO createCampus(CreateCampusRequest request) {
        Campus campus = new Campus();
        campus.setTenantId(TenantContext.getTenantId());
        campus.setCampusCode(request.getCampusCode());
        campus.setCampusName(request.getCampusName());
        campus.setAddress(request.getAddress());
        campus.setStatus(1);
        campusMapper.insert(campus);
        return toCampusVO(campus);
    }

    public List<RoleVO> listRoles() {
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getTenantId, TenantContext.getTenantId())
                        .eq(SysRole::getDeleted, 0)
                        .orderByAsc(SysRole::getSortOrder))
                .stream().map(this::toRoleVO).collect(Collectors.toList());
    }

    public RoleVO getRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND);
        }
        return toRoleVO(role);
    }

    private CampusVO toCampusVO(Campus campus) {
        CampusVO vo = new CampusVO();
        BeanUtils.copyProperties(campus, vo);
        return vo;
    }

    private RoleVO toRoleVO(SysRole role) {
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        return vo;
    }
}
