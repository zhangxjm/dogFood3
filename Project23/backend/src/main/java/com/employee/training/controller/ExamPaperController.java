package com.employee.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employee.training.common.PageResult;
import com.employee.training.common.Result;
import com.employee.training.entity.ExamPaper;
import com.employee.training.entity.User;
import com.employee.training.service.ExamPaperService;
import com.employee.training.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExamPaperController {

    private final ExamPaperService examPaperService;
    private final UserService userService;

    @GetMapping("/public/exam-papers")
    public Result<PageResult<ExamPaper>> listPublished(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String paperName) {
        
        Page<ExamPaper> page = new Page<>(current, size);
        Page<ExamPaper> resultPage = examPaperService.pagePapers(page, paperName, ExamPaper.STATUS_PUBLISHED);
        
        PageResult<ExamPaper> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/admin/exam-papers")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<ExamPaper>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String paperName,
            @RequestParam(required = false) Integer status) {
        
        Page<ExamPaper> page = new Page<>(current, size);
        Page<ExamPaper> resultPage = examPaperService.pagePapers(page, paperName, status);
        
        PageResult<ExamPaper> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/admin/exam-papers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ExamPaper> getById(@PathVariable Long id) {
        ExamPaper paper = examPaperService.getDetail(id);
        if (paper == null) {
            return Result.error("试卷不存在");
        }
        return Result.success(paper);
    }

    @GetMapping("/public/exam-papers/{id}")
    public Result<ExamPaper> getPublishedById(@PathVariable Long id) {
        ExamPaper paper = examPaperService.getDetail(id);
        if (paper == null || paper.getStatus() != ExamPaper.STATUS_PUBLISHED) {
            return Result.error("试卷不存在或未发布");
        }
        return Result.success(paper);
    }

    @PostMapping("/admin/exam-papers")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody ExamPaper paper) {
        paper.setId(null);
        paper.setQuestionCount(0);
        if (paper.getTotalScore() == null) {
            paper.setTotalScore(new BigDecimal("100.00"));
        }
        if (paper.getPassScore() == null) {
            paper.setPassScore(new BigDecimal("60.00"));
        }
        if (paper.getDuration() == null) {
            paper.setDuration(60);
        }
        if (paper.getStatus() == null) {
            paper.setStatus(ExamPaper.STATUS_DRAFT);
        }
        
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            paper.setCreateUserId(currentUser.getId());
        }
        
        examPaperService.save(paper);
        return Result.success();
    }

    @PutMapping("/admin/exam-papers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody ExamPaper paper) {
        paper.setId(id);
        examPaperService.updateById(paper);
        return Result.success();
    }

    @DeleteMapping("/admin/exam-papers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        examPaperService.removeById(id);
        return Result.success();
    }

    @PostMapping("/admin/exam-papers/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> publish(@PathVariable Long id) {
        examPaperService.publish(id);
        return Result.success();
    }

    @PostMapping("/admin/exam-papers/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> archive(@PathVariable Long id) {
        examPaperService.archive(id);
        return Result.success();
    }

    @PostMapping("/admin/exam-papers/{id}/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> addQuestions(@PathVariable Long id, @RequestBody AddQuestionsRequest request) {
        examPaperService.addQuestions(id, request.getQuestionIds());
        return Result.success();
    }

    @DeleteMapping("/admin/exam-papers/{paperId}/questions/{questionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> removeQuestion(@PathVariable Long paperId, @PathVariable Long questionId) {
        examPaperService.removeQuestion(paperId, questionId);
        return Result.success();
    }

    @PutMapping("/admin/exam-papers/{paperId}/questions/{questionId}/order")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateQuestionOrder(@PathVariable Long paperId, 
                                             @PathVariable Long questionId,
                                             @RequestParam Integer sortOrder) {
        examPaperService.updateQuestionOrder(paperId, questionId, sortOrder);
        return Result.success();
    }

    @Data
    public static class AddQuestionsRequest {
        private List<Long> questionIds;
    }
}
