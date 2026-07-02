package com.aitrain.platform.lms.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.lms.application.CourseApplicationService;
import com.aitrain.platform.lms.interfaces.dto.CourseVO;
import com.aitrain.platform.lms.interfaces.dto.CreateCourseRequest;
import com.aitrain.platform.lms.interfaces.dto.TrainingClassVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "LMS-课程与班级")
@RestController
@RequestMapping("/api/v1/lms")
@RequiredArgsConstructor
public class CourseController {

    private final CourseApplicationService courseApplicationService;

    @GetMapping("/courses")
    @PreAuthorize("hasAuthority('lms:course:list')")
    public Result<PageResult<CourseVO>> listCourses(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize) {
        return Result.success(courseApplicationService.listCourses(pageNum, pageSize));
    }

    @GetMapping("/courses/{id}")
    @PreAuthorize("hasAuthority('lms:course:list')")
    public Result<CourseVO> getCourse(@PathVariable Long id) {
        return Result.success(courseApplicationService.getCourse(id));
    }

    @PostMapping("/courses")
    @PreAuthorize("hasAuthority('lms:course:create')")
    public Result<CourseVO> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return Result.success(courseApplicationService.createCourse(request));
    }

    @GetMapping("/classes")
    @PreAuthorize("hasAuthority('lms:class:list')")
    public Result<List<TrainingClassVO>> listClasses(@RequestParam(required = false) Long courseId) {
        return Result.success(courseApplicationService.listClasses(courseId));
    }

    @GetMapping("/classes/{id}")
    @PreAuthorize("hasAuthority('lms:class:list')")
    public Result<TrainingClassVO> getClass(@PathVariable Long id) {
        return Result.success(courseApplicationService.getClass(id));
    }
}
