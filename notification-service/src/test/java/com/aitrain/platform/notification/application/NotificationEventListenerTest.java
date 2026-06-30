package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.domain.event.integration.StudentCreatedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    private NotificationApplicationService notificationService;
    @Mock
    private TodoApplicationService todoService;

    @InjectMocks
    private NotificationEventListener listener;

    @Test
    void onStudentCreated_sendsMessage() {
        StudentCreatedEvent event = new StudentCreatedEvent();
        event.setTenantId(1001L);
        event.setStudentId(1L);
        event.setStudentNo("STU001");
        event.setName("张三");

        listener.onStudentCreated(event);

        verify(notificationService).sendInApp(eq(4001L), eq("新学员建档"), contains("张三"), eq("STUDENT_CREATED"), eq(1L));
    }
}
