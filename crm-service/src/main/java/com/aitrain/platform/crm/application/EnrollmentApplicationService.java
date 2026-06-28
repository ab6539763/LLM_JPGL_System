package com.aitrain.platform.crm.application;

import cn.hutool.core.util.IdUtil;
import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.EnrollmentOrder;
import com.aitrain.platform.crm.domain.entity.Opportunity;
import com.aitrain.platform.crm.domain.enums.EnrollmentOrderStatus;
import com.aitrain.platform.crm.domain.enums.OpportunityStage;
import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.aitrain.platform.crm.infrastructure.mapper.EnrollmentOrderMapper;
import com.aitrain.platform.crm.infrastructure.mapper.OpportunityMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateEnrollmentOrderRequest;
import com.aitrain.platform.crm.interfaces.dto.EnrollmentOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EnrollmentApplicationService {

    private final OpportunityMapper opportunityMapper;
    private final EnrollmentOrderMapper enrollmentOrderMapper;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    @Audited(module = "crm", action = "ORDER_CREATE", targetType = "EnrollmentOrder")
    public EnrollmentOrderVO createOrder(CreateEnrollmentOrderRequest request) {
        Opportunity opportunity = opportunityMapper.selectById(request.getOpportunityId());
        if (opportunity == null) {
            throw new BusinessException(ErrorCode.OPPORTUNITY_NOT_FOUND);
        }

        BigDecimal discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal payable = request.getOriginalPrice().subtract(discount);
        if (payable.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "应付金额不能为负");
        }

        EnrollmentOrder order = new EnrollmentOrder();
        order.setTenantId(TenantContext.getTenantId());
        order.setOrderNo(generateOrderNo());
        order.setOpportunityId(opportunity.getId());
        order.setCustomerId(opportunity.getCustomerId());
        order.setLeadId(opportunity.getLeadId());
        order.setCourseId(opportunity.getCourseId());
        order.setCourseName(request.getCourseName() != null ? request.getCourseName() : opportunity.getCourseName());
        order.setOriginalPrice(request.getOriginalPrice());
        order.setDiscountAmount(discount);
        order.setPayableAmount(payable);
        order.setStatus(EnrollmentOrderStatus.PENDING_PAY.name());
        enrollmentOrderMapper.insert(order);

        opportunity.setStage(OpportunityStage.S5.name());
        opportunityMapper.updateById(opportunity);

        return toVO(order);
    }

    @Transactional
    @Audited(module = "crm", action = "ORDER_PAY", targetType = "EnrollmentOrder")
    public EnrollmentOrderVO confirmPayment(Long orderId) {
        EnrollmentOrder order = enrollmentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!EnrollmentOrderStatus.PENDING_PAY.name().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        order.setStatus(EnrollmentOrderStatus.PAID.name());
        order.setPaidAt(LocalDateTime.now());
        enrollmentOrderMapper.updateById(order);

        OrderPaidEvent event = new OrderPaidEvent();
        event.setOrderId(order.getId());
        event.setOrderNo(order.getOrderNo());
        event.setCustomerId(order.getCustomerId());
        event.setLeadId(order.getLeadId());
        event.setCourseId(order.getCourseId());
        event.setCourseName(order.getCourseName());
        event.setAmount(order.getPayableAmount());
        eventPublisher.publish(event);

        return toVO(order);
    }

    public EnrollmentOrderVO getOrder(Long id) {
        EnrollmentOrder order = enrollmentOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return toVO(order);
    }

    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.fastSimpleUUID().substring(0, 4).toUpperCase();
    }

    private EnrollmentOrderVO toVO(EnrollmentOrder order) {
        EnrollmentOrderVO vo = new EnrollmentOrderVO();
        BeanUtils.copyProperties(order, vo);
        return vo;
    }
}
