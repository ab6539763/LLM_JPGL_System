package com.aitrain.platform.lms.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Course;
import com.aitrain.platform.lms.domain.entity.TrainingClass;
import com.aitrain.platform.lms.infrastructure.mapper.CourseMapper;
import com.aitrain.platform.lms.infrastructure.mapper.TrainingClassMapper;
import com.aitrain.platform.lms.interfaces.dto.CourseVO;
import com.aitrain.platform.lms.interfaces.dto.CreateCourseRequest;
import com.aitrain.platform.lms.interfaces.dto.TrainingClassVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseApplicationService {

    private final CourseMapper courseMapper;
    private final TrainingClassMapper trainingClassMapper;

    public PageResult<CourseVO> listCourses(long pageNum, long pageSize) {
        Page<Course> page = courseMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Course>()
                        .eq(Course::getTenantId, TenantContext.getTenantId())
                        .eq(Course::getDeleted, 0)
                        .orderByDesc(Course::getCreatedAt));
        List<CourseVO> list = page.getRecords().stream().map(this::toCourseVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    public CourseVO getCourse(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND);
        }
        return toCourseVO(course);
    }

    @Transactional
    public CourseVO createCourse(CreateCourseRequest request) {
        Course course = new Course();
        course.setTenantId(TenantContext.getTenantId());
        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        course.setCourseType(request.getCourseType() != null ? request.getCourseType() : "OFFLINE");
        course.setTotalLessons(request.getTotalLessons());
        course.setTotalHours(request.getTotalHours());
        course.setPrice(request.getPrice());
        course.setCategory(request.getCategory());
        course.setStatus(1);
        courseMapper.insert(course);
        return toCourseVO(course);
    }

    public List<TrainingClassVO> listClasses(Long courseId) {
        LambdaQueryWrapper<TrainingClass> wrapper = new LambdaQueryWrapper<TrainingClass>()
                .eq(TrainingClass::getTenantId, TenantContext.getTenantId())
                .eq(TrainingClass::getDeleted, 0)
                .orderByDesc(TrainingClass::getCreatedAt);
        if (courseId != null) {
            wrapper.eq(TrainingClass::getCourseId, courseId);
        }
        return trainingClassMapper.selectList(wrapper).stream()
                .map(this::toClassVO).collect(Collectors.toList());
    }

    public TrainingClassVO getClass(Long id) {
        TrainingClass tc = trainingClassMapper.selectById(id);
        if (tc == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        return toClassVO(tc);
    }

    private CourseVO toCourseVO(Course course) {
        CourseVO vo = new CourseVO();
        BeanUtils.copyProperties(course, vo);
        return vo;
    }

    private TrainingClassVO toClassVO(TrainingClass tc) {
        TrainingClassVO vo = new TrainingClassVO();
        BeanUtils.copyProperties(tc, vo);
        return vo;
    }
}
