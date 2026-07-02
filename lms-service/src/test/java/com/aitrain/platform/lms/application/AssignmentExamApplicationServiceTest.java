package com.aitrain.platform.lms.application;

import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Assignment;
import com.aitrain.platform.lms.domain.entity.Exam;
import com.aitrain.platform.lms.domain.entity.ExamScore;
import com.aitrain.platform.lms.infrastructure.mapper.AssignmentMapper;
import com.aitrain.platform.lms.infrastructure.mapper.ExamMapper;
import com.aitrain.platform.lms.infrastructure.mapper.ExamScoreMapper;
import com.aitrain.platform.lms.interfaces.dto.CreateAssignmentRequest;
import com.aitrain.platform.lms.interfaces.dto.CreateExamRequest;
import com.aitrain.platform.lms.interfaces.dto.RecordExamScoreRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssignmentExamApplicationServiceTest {

    @Mock
    private AssignmentMapper assignmentMapper;
    @Mock
    private ExamMapper examMapper;
    @Mock
    private ExamScoreMapper examScoreMapper;

    @InjectMocks
    private AssignmentExamApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void createAssignment_returnsId() {
        when(assignmentMapper.insert(any(Assignment.class))).thenAnswer(inv -> {
            Assignment a = inv.getArgument(0);
            a.setId(1L);
            return 1;
        });

        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setClassId(10L);
        request.setTitle("作业1");
        request.setDueAt(LocalDateTime.now().plusDays(7));

        assertThat(service.createAssignment(request)).isEqualTo(1L);
    }

    @Test
    void createExam_returnsId() {
        when(examMapper.insert(any(Exam.class))).thenAnswer(inv -> {
            Exam e = inv.getArgument(0);
            e.setId(2L);
            return 1;
        });

        CreateExamRequest request = new CreateExamRequest();
        request.setClassId(10L);
        request.setExamName("期中考试");
        request.setTotalScore(new BigDecimal("100"));
        request.setPassScore(new BigDecimal("60"));

        assertThat(service.createExam(request)).isEqualTo(2L);
    }

    @Test
    void recordExamScore_marksPassed() {
        Exam exam = new Exam();
        exam.setPassScore(new BigDecimal("60"));
        when(examMapper.selectById(2L)).thenReturn(exam);

        RecordExamScoreRequest request = new RecordExamScoreRequest();
        request.setExamId(2L);
        request.setStudentId(100L);
        request.setScore(new BigDecimal("85"));

        service.recordExamScore(request);

        verifyInsertPassed();
    }

    private void verifyInsertPassed() {
        org.mockito.Mockito.verify(examScoreMapper).insert(org.mockito.ArgumentMatchers.argThat(
                (ExamScore score) -> Boolean.TRUE.equals(score.getPassed())));
    }
}
