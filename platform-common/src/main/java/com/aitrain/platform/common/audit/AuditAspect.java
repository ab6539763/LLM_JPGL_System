package com.aitrain.platform.common.audit;

import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.common.util.TraceIdUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作审计切面，异步落库不可篡改审计日志。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(audited)")
    public Object around(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        Object result = joinPoint.proceed();
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setTenantId(TenantContext.getTenantId());
            auditLog.setOperatorId(TenantContext.getUserId());
            auditLog.setOperatorName(TenantContext.getUsername());
            auditLog.setModule(audited.module());
            auditLog.setAction(audited.action());
            auditLog.setTargetType(audited.targetType());
            auditLog.setTraceId(TraceIdUtils.getTraceId());

            Object[] args = joinPoint.getArgs();
            if (args.length > 0) {
                auditLog.setBeforeData(objectMapper.writeValueAsString(args[0]));
            }
            if (result != null) {
                auditLog.setAfterData(objectMapper.writeValueAsString(result));
            }

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                auditLog.setIpAddress(request.getRemoteAddr());
                auditLog.setUserAgent(request.getHeader("User-Agent"));
            }

            auditLogMapper.insert(auditLog);
        } catch (Exception ex) {
            log.error("审计日志写入失败", ex);
        }
        return result;
    }
}
