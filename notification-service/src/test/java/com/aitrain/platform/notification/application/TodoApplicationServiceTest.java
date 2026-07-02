package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.notification.domain.entity.Todo;
import com.aitrain.platform.notification.infrastructure.mapper.TodoMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoApplicationServiceTest {

    @Mock
    private TodoMapper todoMapper;

    @InjectMocks
    private TodoApplicationService service;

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
    void createTodo_skipsNullAssignee() {
        service.createTodo(null, "FOLLOW", "跟进线索", "LEAD", 1L, LocalDateTime.now());
        verify(todoMapper, never()).insert(any(Todo.class));
    }

    @Test
    void createTodo_insertsRecord() {
        service.createTodo(3001L, "FOLLOW", "跟进线索", "LEAD", 1L, LocalDateTime.now());
        verify(todoMapper).insert(any(Todo.class));
    }

    @Test
    void markDone_updatesStatus() {
        Todo todo = new Todo();
        todo.setId(1L);
        todo.setAssigneeId(3001L);
        todo.setStatus("PENDING");
        when(todoMapper.selectById(1L)).thenReturn(todo);

        service.markDone(1L);

        verify(todoMapper).updateById(todo);
        assert "DONE".equals(todo.getStatus());
    }

    @Test
    void listTodos_returnsPage() {
        Todo todo = new Todo();
        todo.setTitle("待办");
        Page<Todo> page = new Page<>(1, 20);
        page.setRecords(List.of(todo));
        page.setTotal(1);
        when(todoMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = service.listTodos(1, 20, "PENDING");

        assert result.getTotal() == 1;
    }
}
