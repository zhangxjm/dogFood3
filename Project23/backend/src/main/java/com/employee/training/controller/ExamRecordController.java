package com.employee.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employee.training.common.PageResult;
import com.employee.training.common.Result;
import com.employee.training.entity.ExamRecord;
import com.employee.training.entity.User;
import com.employee.training.service.ExamRecordService;
import com.employee.training.service.UserAnswerService;
import com.employee.training.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExamRecordController {

    private final ExamRecordService examRecordService;
    private final UserService userService;
    private final UserAnswerService userAnswerService;

    @PostMapping("/user/exams/{paperId}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<ExamRecord> startExam(@PathVariable Long paperId) {
        ExamRecord record = examRecordService.startExam(paperId);
        return Result.success(record);
    }

    @PostMapping("/user/exams/{examRecordId}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Void> submitExam(@PathVariable Long examRecordId) {
        examRecordService.submitExam(examRecordId);
        return Result.success();
    }

    @PostMapping("/user/exams/{examRecordId}/answers")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Void> saveAnswer(@PathVariable Long examRecordId, @RequestBody SaveAnswerRequest request) {
        userAnswerService.saveAnswer(examRecordId, request.getQuestionId(), request.getUserAnswer());
        return Result.success();
    }

    @GetMapping("/user/exams/my-records")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<PageResult<ExamRecord>> getMyRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        Page<ExamRecord> page = new Page<>(current, size);
        Page<ExamRecord> resultPage = examRecordService.pageMyRecords(page, currentUser.getId());
        
        PageResult<ExamRecord> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/user/exams/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<ExamRecord> getMyRecordDetail(@PathVariable Long id) {
        ExamRecord record = examRecordService.getDetail(id);
        if (record == null) {
            return Result.error("考试记录不存在");
        }
        
        User currentUser = userService.getCurrentUser();
        if (currentUser != null && !User.ROLE_ADMIN.equals(currentUser.getRole())) {
            if (!currentUser.getId().equals(record.getUserId())) {
                return Result.error(403, "无权限查看");
            }
        }
        
        return Result.success(record);
    }

    @GetMapping("/admin/exam-records")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ExamRecord>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long paperId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        
        Page<ExamRecord> page = new Page<>(current, size);
        Page<ExamRecord> resultPage = examRecordService.pageAllRecords(page, paperId, userId, status);
        
        PageResult<ExamRecord> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/admin/exam-records/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ExamRecord> getDetail(@PathVariable Long id) {
        ExamRecord record = examRecordService.getDetail(id);
        if (record == null) {
            return Result.error("考试记录不存在");
        }
        return Result.success(record);
    }

    @PostMapping("/admin/exam-records/{id}/grade")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> grade(@PathVariable Long id) {
        examRecordService.autoGrade(id);
        return Result.success();
    }

    @Data
    public static class SaveAnswerRequest {
        private Long questionId;
        private String userAnswer;
    }
}
