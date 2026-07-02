package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.notification.domain.entity.Message;
import com.aitrain.platform.notification.infrastructure.mapper.MessageMapper;
import com.aitrain.platform.notification.interfaces.dto.MessageVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationApplicationService {

    private final MessageMapper messageMapper;

    @Transactional
    public void sendInApp(Long receiverId, String title, String content, String bizType, Long bizId) {
        if (receiverId == null) {
            return;
        }
        Message message = new Message();
        message.setTenantId(TenantContext.getTenantId());
        message.setReceiverId(receiverId);
        message.setChannel("IN_APP");
        message.setTitle(title);
        message.setContent(content);
        message.setReadStatus(0);
        message.setBizType(bizType);
        message.setBizId(bizId);
        messageMapper.insert(message);
        log.info("发送站内信: receiver={}, title={}", receiverId, title);
    }

    public PageResult<MessageVO> listMessages(long pageNum, long pageSize, Integer readStatus) {
        Long receiverId = TenantContext.getUserId();
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getTenantId, TenantContext.getTenantId())
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getDeleted, 0)
                .orderByDesc(Message::getCreatedAt);
        if (readStatus != null) {
            wrapper.eq(Message::getReadStatus, readStatus);
        }
        Page<Message> page = messageMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<MessageVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    @Transactional
    public void markRead(Long id) {
        Message message = messageMapper.selectById(id);
        if (message != null && message.getReceiverId().equals(TenantContext.getUserId())) {
            message.setReadStatus(1);
            messageMapper.updateById(message);
        }
    }

    private MessageVO toVO(Message message) {
        MessageVO vo = new MessageVO();
        BeanUtils.copyProperties(message, vo);
        return vo;
    }
}
