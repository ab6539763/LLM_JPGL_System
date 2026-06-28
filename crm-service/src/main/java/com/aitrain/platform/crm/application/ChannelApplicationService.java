package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Channel;
import com.aitrain.platform.crm.domain.entity.ScrmTouchpoint;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.infrastructure.mapper.ChannelMapper;
import com.aitrain.platform.crm.infrastructure.mapper.ScrmTouchpointMapper;
import com.aitrain.platform.crm.interfaces.dto.ChannelVO;
import com.aitrain.platform.crm.interfaces.dto.CreateChannelRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateScrmTouchpointRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChannelApplicationService {

    private final ChannelMapper channelMapper;
    private final ScrmTouchpointMapper scrmTouchpointMapper;
    private final ComplianceCheckService complianceCheckService;

    public List<ChannelVO> listChannels() {
        return channelMapper.selectList(new LambdaQueryWrapper<Channel>()
                        .eq(Channel::getTenantId, TenantContext.getTenantId())
                        .eq(Channel::getDeleted, 0)
                        .orderByAsc(Channel::getChannelCode))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public ChannelVO createChannel(CreateChannelRequest request) {
        Long count = channelMapper.selectCount(new LambdaQueryWrapper<Channel>()
                .eq(Channel::getTenantId, TenantContext.getTenantId())
                .eq(Channel::getChannelCode, request.getChannelCode())
                .eq(Channel::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException(ErrorCode.CONFLICT.getCode(), "渠道编码已存在");
        }
        Channel channel = new Channel();
        channel.setTenantId(TenantContext.getTenantId());
        channel.setChannelCode(request.getChannelCode());
        channel.setChannelName(request.getChannelName());
        channel.setCostModel(request.getCostModel() != null ? request.getCostModel() : "FIXED");
        channel.setUnitCost(request.getUnitCost());
        channel.setStatus(1);
        channelMapper.insert(channel);
        return toVO(channel);
    }

    @Transactional
    public void createTouchpoint(CreateScrmTouchpointRequest request) {
        if (request.getContent() != null) {
            complianceCheckService.checkContent("FOLLOW_NOTE", request.getContent());
        }
        ScrmTouchpoint tp = new ScrmTouchpoint();
        tp.setTenantId(TenantContext.getTenantId());
        tp.setLeadId(request.getLeadId());
        tp.setCustomerId(request.getCustomerId());
        tp.setTouchType(request.getTouchType());
        tp.setContent(request.getContent());
        tp.setExternalUserId(request.getExternalUserId());
        tp.setOperatorId(TenantContext.getUserId());
        scrmTouchpointMapper.insert(tp);
    }

    private ChannelVO toVO(Channel channel) {
        ChannelVO vo = new ChannelVO();
        BeanUtils.copyProperties(channel, vo);
        return vo;
    }
}
