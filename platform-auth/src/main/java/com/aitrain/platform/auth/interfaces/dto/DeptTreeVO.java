package com.aitrain.platform.auth.interfaces.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DeptTreeVO {

    private Long id;
    private Long parentId;
    private String deptName;
    private Long campusId;
    private Integer sortOrder;
    private String leaderName;
    private List<DeptTreeVO> children = new ArrayList<>();
}
