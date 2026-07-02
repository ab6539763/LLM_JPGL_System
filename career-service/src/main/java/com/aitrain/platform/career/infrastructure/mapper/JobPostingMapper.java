package com.aitrain.platform.career.infrastructure.mapper;

import com.aitrain.platform.career.domain.entity.JobPosting;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobPostingMapper extends BaseMapper<JobPosting> {
}
