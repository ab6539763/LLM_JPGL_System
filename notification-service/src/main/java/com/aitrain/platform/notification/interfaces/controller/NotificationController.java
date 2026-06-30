package com.aitrain.platform.notification.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.notification.application.NotificationApplicationService;
import com.aitrain.platform.notification.application.TodoApplicationService;
import com.aitrain.platform.notification.interfaces.dto.MessageVO;
import com.aitrain.platform.notification.interfaces.dto.TodoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "通知中心")
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationApplicationService notificationApplicationService;
    private final TodoApplicationService todoApplicationService;

    @Operation(summary = "消息列表")
    @GetMapping("/messages")
    @PreAuthorize("hasAuthority('notification:message:list')")
    public Result<PageResult<MessageVO>> listMessages(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) Integer readStatus) {
        return Result.success(notificationApplicationService.listMessages(pageNum, pageSize, readStatus));
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/messages/{id}/read")
    @PreAuthorize("hasAuthority('notification:message:read')")
    public Result<Void> markRead(@PathVariable Long id) {
        notificationApplicationService.markRead(id);
        return Result.success();
    }

    @Operation(summary = "待办列表")
    @GetMapping("/todos")
    @PreAuthorize("hasAuthority('notification:todo:list')")
    public Result<PageResult<TodoVO>> listTodos(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String status) {
        return Result.success(todoApplicationService.listTodos(pageNum, pageSize, status));
    }

    @Operation(summary = "完成待办")
    @PutMapping("/todos/{id}/done")
    @PreAuthorize("hasAuthority('notification:todo:done')")
    public Result<Void> markDone(@PathVariable Long id) {
        todoApplicationService.markDone(id);
        return Result.success();
    }
}
