package com.aitrain.platform.student.infrastructure.mapper;

import com.aitrain.platform.student.domain.entity.ClassEnrollment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ClassEnrollmentMapper extends BaseMapper<ClassEnrollment> {
}
