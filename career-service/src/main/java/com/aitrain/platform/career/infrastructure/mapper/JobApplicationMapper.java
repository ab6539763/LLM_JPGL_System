package com.aitrain.platform.career.infrastructure.mapper;

import com.aitrain.platform.career.domain.entity.JobApplication;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobApplicationMapper extends BaseMapper<JobApplication> {
}
