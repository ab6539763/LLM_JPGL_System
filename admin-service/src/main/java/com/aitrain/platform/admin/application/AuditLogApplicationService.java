package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.interfaces.dto.AuditLogVO;
import com.aitrain.platform.common.audit.AuditLog;
import com.aitrain.platform.common.audit.AuditLogMapper;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditLogApplicationService {

    private final AuditLogMapper auditLogMapper;

    public PageResult<AuditLogVO> list(long pageNum, long pageSize, String module,
                                       String action, LocalDateTime from, LocalDateTime to) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getTenantId, TenantContext.getTenantId())
                .eq(AuditLog::getDeleted, 0)
                .orderByDesc(AuditLog::getCreatedAt);
        if (module != null && !module.isBlank()) {
            wrapper.eq(AuditLog::getModule, module);
        }
        if (action != null && !action.isBlank()) {
            wrapper.eq(AuditLog::getAction, action);
        }
        if (from != null) {
            wrapper.ge(AuditLog::getCreatedAt, from);
        }
        if (to != null) {
            wrapper.le(AuditLog::getCreatedAt, to);
        }
        Page<AuditLog> page = auditLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<AuditLogVO> list = page.getRecords().stream().map(log -> {
            AuditLogVO vo = new AuditLogVO();
            BeanUtils.copyProperties(log, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }
}
