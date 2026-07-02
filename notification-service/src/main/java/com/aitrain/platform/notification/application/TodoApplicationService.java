package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.notification.domain.entity.Todo;
import com.aitrain.platform.notification.infrastructure.mapper.TodoMapper;
import com.aitrain.platform.notification.interfaces.dto.TodoVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TodoApplicationService {

    private final TodoMapper todoMapper;

    @Transactional
    public void createTodo(Long assigneeId, String todoType, String title,
                           String bizType, Long bizId, LocalDateTime dueAt) {
        if (assigneeId == null) {
            return;
        }
        Todo todo = new Todo();
        todo.setTenantId(TenantContext.getTenantId());
        todo.setAssigneeId(assigneeId);
        todo.setTodoType(todoType);
        todo.setTitle(title);
        todo.setBizType(bizType);
        todo.setBizId(bizId);
        todo.setDueAt(dueAt);
        todo.setStatus("PENDING");
        todoMapper.insert(todo);
        log.info("创建待办: assignee={}, type={}", assigneeId, todoType);
    }

    public PageResult<TodoVO> listTodos(long pageNum, long pageSize, String status) {
        Long assigneeId = TenantContext.getUserId();
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<Todo>()
                .eq(Todo::getTenantId, TenantContext.getTenantId())
                .eq(Todo::getAssigneeId, assigneeId)
                .eq(Todo::getDeleted, 0)
                .orderByAsc(Todo::getDueAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(Todo::getStatus, status);
        }
        Page<Todo> page = todoMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<TodoVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    @Transactional
    public void markDone(Long id) {
        Todo todo = todoMapper.selectById(id);
        if (todo != null && todo.getAssigneeId().equals(TenantContext.getUserId())) {
            todo.setStatus("DONE");
            todoMapper.updateById(todo);
        }
    }

    private TodoVO toVO(Todo todo) {
        TodoVO vo = new TodoVO();
        BeanUtils.copyProperties(todo, vo);
        return vo;
    }
}
