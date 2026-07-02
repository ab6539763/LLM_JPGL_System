package com.aitrain.platform.common.tenant;

import com.aitrain.platform.common.util.TraceIdUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 链路追踪与租户上下文过滤器（JWT 解析前先从 Header 读取租户 ID）。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = request.getHeader(TraceIdUtils.TRACE_ID_KEY);
        if (!StringUtils.hasText(traceId)) {
            traceId = TraceIdUtils.generateTraceId();
        }
        TraceIdUtils.setTraceId(traceId);
        response.setHeader(TraceIdUtils.TRACE_ID_KEY, traceId);

        String tenantHeader = request.getHeader(TENANT_HEADER);
        if (StringUtils.hasText(tenantHeader)) {
            try {
                TenantContext.setTenantId(Long.parseLong(tenantHeader));
            } catch (NumberFormatException ignored) {
                // JWT 过滤器会进一步校验
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TraceIdUtils.clear();
            TenantContext.clear();
        }
    }
}
