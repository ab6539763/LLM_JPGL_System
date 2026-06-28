package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.SysDept;
import com.aitrain.platform.auth.infrastructure.mapper.SysDeptMapper;
import com.aitrain.platform.auth.interfaces.dto.CreateDeptRequest;
import com.aitrain.platform.auth.interfaces.dto.DeptTreeVO;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 组织架构应用服务。
 */
@Service
@RequiredArgsConstructor
public class DeptApplicationService {

    private final SysDeptMapper sysDeptMapper;

    public List<DeptTreeVO> getDeptTree() {
        List<SysDept> depts = sysDeptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getTenantId, TenantContext.getTenantId())
                .eq(SysDept::getDeleted, 0)
                .eq(SysDept::getStatus, 1)
                .orderByAsc(SysDept::getSortOrder));

        Map<Long, DeptTreeVO> map = depts.stream().collect(Collectors.toMap(
                SysDept::getId,
                d -> {
                    DeptTreeVO vo = new DeptTreeVO();
                    BeanUtils.copyProperties(d, vo);
                    return vo;
                }
        ));

        List<DeptTreeVO> roots = new ArrayList<>();
        for (SysDept dept : depts) {
            DeptTreeVO node = map.get(dept.getId());
            if (dept.getParentId() == null || dept.getParentId() == 0) {
                roots.add(node);
            } else {
                DeptTreeVO parent = map.get(dept.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                }
            }
        }
        return roots;
    }

    @Transactional
    public DeptTreeVO createDept(CreateDeptRequest request) {
        SysDept dept = new SysDept();
        dept.setTenantId(TenantContext.getTenantId());
        dept.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        dept.setCampusId(request.getCampusId());
        dept.setDeptName(request.getDeptName());
        dept.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        dept.setLeaderName(request.getLeaderName());
        dept.setStatus(1);

        if (dept.getParentId() > 0) {
            SysDept parent = sysDeptMapper.selectById(dept.getParentId());
            if (parent == null) {
                throw new BusinessException(ErrorCode.DEPT_NOT_FOUND);
            }
            dept.setDeptPath(parent.getDeptPath() + "/" + dept.getParentId());
        } else {
            dept.setDeptPath("0");
        }

        sysDeptMapper.insert(dept);
        dept.setDeptPath(dept.getDeptPath() + "/" + dept.getId());
        sysDeptMapper.updateById(dept);

        DeptTreeVO vo = new DeptTreeVO();
        BeanUtils.copyProperties(dept, vo);
        return vo;
    }
}
