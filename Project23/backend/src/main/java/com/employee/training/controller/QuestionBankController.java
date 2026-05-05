package com.employee.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employee.training.common.PageResult;
import com.employee.training.common.Result;
import com.employee.training.entity.QuestionBank;
import com.employee.training.entity.User;
import com.employee.training.service.QuestionBankService;
import com.employee.training.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuestionBankController {

    private final QuestionBankService questionBankService;
    private final UserService userService;

    @GetMapping("/admin/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<QuestionBank>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String content) {
        
        Page<QuestionBank> page = new Page<>(current, size);
        Page<QuestionBank> resultPage = questionBankService.pageQuestions(
                page, questionType, difficulty, categoryId, content);
        
        PageResult<QuestionBank> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/admin/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<QuestionBank> getById(@PathVariable Long id) {
        QuestionBank question = questionBankService.getById(id);
        if (question == null) {
            return Result.error("题目不存在");
        }
        return Result.success(question);
    }

    @PostMapping("/admin/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody QuestionBank question) {
        question.setId(null);
        if (question.getScore() == null) {
            question.setScore(new BigDecimal("1.00"));
        }
        if (question.getDifficulty() == null) {
            question.setDifficulty(QuestionBank.DIFFICULTY_MEDIUM);
        }
        if (question.getStatus() == null) {
            question.setStatus(1);
        }
        
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            question.setCreateUserId(currentUser.getId());
        }
        
        questionBankService.save(question);
        return Result.success();
    }

    @PostMapping("/admin/questions/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> createBatch(@RequestBody List<QuestionBank> questions) {
        User currentUser = userService.getCurrentUser();
        
        for (QuestionBank question : questions) {
            question.setId(null);
            if (question.getScore() == null) {
                question.setScore(new BigDecimal("1.00"));
            }
            if (question.getDifficulty() == null) {
                question.setDifficulty(QuestionBank.DIFFICULTY_MEDIUM);
            }
            if (question.getStatus() == null) {
                question.setStatus(1);
            }
            if (currentUser != null) {
                question.setCreateUserId(currentUser.getId());
            }
        }
        
        questionBankService.saveBatch(questions);
        return Result.success();
    }

    @PutMapping("/admin/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody QuestionBank question) {
        question.setId(id);
        questionBankService.updateById(question);
        return Result.success();
    }

    @DeleteMapping("/admin/questions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        questionBankService.removeById(id);
        return Result.success();
    }

    @DeleteMapping("/admin/questions/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        questionBankService.removeByIds(ids);
        return Result.success();
    }
}
