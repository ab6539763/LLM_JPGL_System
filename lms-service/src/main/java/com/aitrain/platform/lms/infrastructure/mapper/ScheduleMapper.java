package com.aitrain.platform.lms.infrastructure.mapper;

import com.aitrain.platform.lms.domain.entity.Schedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
}
