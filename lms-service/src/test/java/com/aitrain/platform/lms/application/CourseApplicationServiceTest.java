package com.aitrain.platform.lms.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Course;
import com.aitrain.platform.lms.domain.entity.TrainingClass;
import com.aitrain.platform.lms.infrastructure.mapper.CourseMapper;
import com.aitrain.platform.lms.infrastructure.mapper.TrainingClassMapper;
import com.aitrain.platform.lms.interfaces.dto.CreateCourseRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseApplicationServiceTest {

    @Mock
    private CourseMapper courseMapper;
    @Mock
    private TrainingClassMapper trainingClassMapper;

    @InjectMocks
    private CourseApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listCourses_returnsPage() {
        Course course = new Course();
        course.setId(1L);
        course.setCourseName("大模型应用开发");

        Page<Course> page = new Page<>(1, 20);
        page.setRecords(List.of(course));
        page.setTotal(1);
        when(courseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResult<?> result = service.listCourses(1, 20);

        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    void getCourse_notFound() {
        when(courseMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.getCourse(99L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void getCourse_success() {
        Course course = new Course();
        course.setId(1L);
        course.setCourseName("大模型应用开发");
        when(courseMapper.selectById(1L)).thenReturn(course);

        assertThat(service.getCourse(1L).getCourseName()).isEqualTo("大模型应用开发");
    }

    @Test
    void createCourse() {
        when(courseMapper.insert(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(5L);
            return 1;
        });

        CreateCourseRequest request = new CreateCourseRequest();
        request.setCourseCode("LLM-001");
        request.setCourseName("大模型训练营");
        request.setTotalLessons(48);
        request.setPrice(new BigDecimal("19800"));

        assertThat(service.createCourse(request).getCourseCode()).isEqualTo("LLM-001");
    }

    @Test
    void listClasses() {
        TrainingClass tc = new TrainingClass();
        tc.setId(1L);
        tc.setClassName("一期班");
        when(trainingClassMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(tc));

        assertThat(service.listClasses(1L)).hasSize(1);
    }

    @Test
    void getClass_notFound() {
        when(trainingClassMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.getClass(99L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void getClass_success() {
        TrainingClass tc = new TrainingClass();
        tc.setId(1L);
        tc.setClassName("一期班");
        when(trainingClassMapper.selectById(1L)).thenReturn(tc);

        assertThat(service.getClass(1L).getClassName()).isEqualTo("一期班");
    }
}
