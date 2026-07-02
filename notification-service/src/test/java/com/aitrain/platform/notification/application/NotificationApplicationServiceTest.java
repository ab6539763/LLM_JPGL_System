package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.notification.domain.entity.Message;
import com.aitrain.platform.notification.infrastructure.mapper.MessageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationApplicationServiceTest {

    @Mock
    private MessageMapper messageMapper;

    @InjectMocks
    private NotificationApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
        TenantContext.setUserId(3001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void sendInApp_skipsNullReceiver() {
        service.sendInApp(null, "title", "content", "STUDENT", 1L);
        verify(messageMapper, never()).insert(any(Message.class));
    }

    @Test
    void sendInApp_insertsMessage() {
        service.sendInApp(3001L, "欢迎", "学员档案已创建", "STUDENT", 100L);
        verify(messageMapper).insert(any(Message.class));
    }

    @Test
    void markRead_updatesWhenOwnerMatches() {
        Message message = new Message();
        message.setId(1L);
        message.setReceiverId(3001L);
        message.setReadStatus(0);
        when(messageMapper.selectById(1L)).thenReturn(message);

        service.markRead(1L);

        verify(messageMapper).updateById(message);
        assert message.getReadStatus() == 1;
    }

    @Test
    void listMessages_returnsPage() {
        Message message = new Message();
        message.setTitle("通知");
        Page<Message> page = new Page<>(1, 20);
        page.setRecords(List.of(message));
        page.setTotal(1);
        when(messageMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = service.listMessages(1, 20, 0);

        assert result.getTotal() == 1;
    }
}
