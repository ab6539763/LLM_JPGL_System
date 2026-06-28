package com.aitrain.platform.crm.interfaces.controller;

import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.crm.application.ChannelApplicationService;
import com.aitrain.platform.crm.interfaces.dto.ChannelVO;
import com.aitrain.platform.crm.interfaces.dto.CreateChannelRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateScrmTouchpointRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "CRM-渠道与SCRM")
@RestController
@RequestMapping("/api/v1/crm")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelApplicationService channelApplicationService;

    @Operation(summary = "渠道列表")
    @GetMapping("/channels")
    @PreAuthorize("hasAuthority('crm:channel:list')")
    public Result<List<ChannelVO>> listChannels() {
        return Result.success(channelApplicationService.listChannels());
    }

    @Operation(summary = "创建渠道")
    @PostMapping("/channels")
    @PreAuthorize("hasAuthority('crm:channel:create')")
    public Result<ChannelVO> createChannel(@Valid @RequestBody CreateChannelRequest request) {
        return Result.success(channelApplicationService.createChannel(request));
    }

    @Operation(summary = "记录SCRM触点")
    @PostMapping("/scrm/touchpoints")
    @PreAuthorize("hasAuthority('crm:scrm:create')")
    public Result<Void> createTouchpoint(@Valid @RequestBody CreateScrmTouchpointRequest request) {
        channelApplicationService.createTouchpoint(request);
        return Result.success();
    }
}
