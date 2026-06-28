package com.aitrain.platform.career.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobPostingVO {
    private Long id;
    private Long companyId;
    private String jobTitle;
    private String jobDescription;
    private String location;
    private String employmentType;
    private String status;
    private LocalDateTime publishedAt;
}
