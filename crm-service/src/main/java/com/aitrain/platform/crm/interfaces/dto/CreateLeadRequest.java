package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateLeadRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    private Long channelId;
    private Long intendedCourseId;
    private String utmSource;
    private String utmCampaign;
    /** 是否直接分配给当前用户 */
    private Boolean assignToMe;
}
