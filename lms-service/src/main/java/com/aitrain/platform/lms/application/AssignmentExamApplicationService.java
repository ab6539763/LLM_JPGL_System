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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignmentExamApplicationService {

    private final AssignmentMapper assignmentMapper;
    private final ExamMapper examMapper;
    private final ExamScoreMapper examScoreMapper;

    @Transactional
    public Long createAssignment(CreateAssignmentRequest request) {
        Assignment assignment = new Assignment();
        assignment.setTenantId(TenantContext.getTenantId());
        assignment.setClassId(request.getClassId());
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setDueAt(request.getDueAt());
        assignmentMapper.insert(assignment);
        return assignment.getId();
    }

    @Transactional
    public Long createExam(CreateExamRequest request) {
        Exam exam = new Exam();
        exam.setTenantId(TenantContext.getTenantId());
        exam.setClassId(request.getClassId());
        exam.setExamName(request.getExamName());
        exam.setTotalScore(request.getTotalScore());
        exam.setPassScore(request.getPassScore());
        exam.setExamAt(request.getExamAt());
        examMapper.insert(exam);
        return exam.getId();
    }

    @Transactional
    public void recordExamScore(RecordExamScoreRequest request) {
        Exam exam = examMapper.selectById(request.getExamId());
        ExamScore score = new ExamScore();
        score.setTenantId(TenantContext.getTenantId());
        score.setExamId(request.getExamId());
        score.setStudentId(request.getStudentId());
        score.setScore(request.getScore());
        score.setPassed(request.getScore().compareTo(exam.getPassScore()) >= 0);
        examScoreMapper.insert(score);
    }
}
