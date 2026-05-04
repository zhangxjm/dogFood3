package com.survey.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.survey.common.Result;
import com.survey.dto.AnswerDTO;
import com.survey.dto.SurveyDTO;
import com.survey.entity.Survey;
import com.survey.service.SurveyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 问卷控制器
 */
@RestController
@RequestMapping("/api/survey")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;

    /**
     * 创建/更新问卷
     */
    @PostMapping("/save")
    public Result<Long> saveSurvey(@RequestBody SurveyDTO surveyDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        
        Long surveyId = surveyService.saveSurvey(surveyDTO, userId, username);
        return Result.success(surveyId);
    }

    /**
     * 发布问卷
     */
    @PostMapping("/publish/{surveyId}")
    public Result<Void> publishSurvey(@PathVariable Long surveyId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        surveyService.publishSurvey(surveyId, userId);
        return Result.success();
    }

    /**
     * 关闭问卷
     */
    @PostMapping("/close/{surveyId}")
    public Result<Void> closeSurvey(@PathVariable Long surveyId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        surveyService.closeSurvey(surveyId, userId);
        return Result.success();
    }

    /**
     * 删除问卷
     */
    @DeleteMapping("/{surveyId}")
    public Result<Void> deleteSurvey(@PathVariable Long surveyId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        boolean isAdmin = "admin".equals(role);
        
        surveyService.deleteSurvey(surveyId, userId, isAdmin);
        return Result.success();
    }

    /**
     * 获取我创建的问卷列表
     */
    @GetMapping("/my")
    public Result<Page<Survey>> getMySurveys(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Survey> page = surveyService.getMySurveys(userId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取所有问卷（管理员）
     */
    @GetMapping("/all")
    public Result<Page<Survey>> getAllSurveys(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            return Result.error("无权限访问");
        }
        Page<Survey> page = surveyService.getAllSurveys(pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取问卷详情
     */
    @GetMapping("/detail/{surveyId}")
    public Result<Survey> getSurveyDetail(@PathVariable Long surveyId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        boolean isAdmin = "admin".equals(role);
        
        Survey survey = surveyService.getSurveyDetail(surveyId, userId, isAdmin);
        return Result.success(survey);
    }

    /**
     * 获取问卷统计数据
     */
    @GetMapping("/statistics/{surveyId}")
    public Result<Map<String, Object>> getStatistics(@PathVariable Long surveyId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        boolean isAdmin = "admin".equals(role);
        
        // 先校验权限
        surveyService.getSurveyDetail(surveyId, userId, isAdmin);
        
        Map<String, Object> stats = surveyService.getSurveyStatistics(surveyId);
        return Result.success(stats);
    }

    /**
     * 获取我已填的问卷列表
     */
    @GetMapping("/answered")
    public Result<Page<Survey>> getAnsweredSurveys(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Survey> page = surveyService.getAnsweredSurveys(userId, pageNum, pageSize);
        return Result.success(page);
    }

    // ==================== 公开接口（无需登录） ====================

    /**
     * 获取公开问卷详情（用于填写）
     */
    @GetMapping("/public/{surveyId}")
    public Result<Survey> getPublicSurvey(@PathVariable Long surveyId) {
        Survey survey = surveyService.getPublicSurvey(surveyId);
        return Result.success(survey);
    }

    /**
     * 提交问卷回答（允许未登录用户提交）
     */
    @PostMapping("/public/submit")
    public Result<Void> submitAnswer(@Valid @RequestBody AnswerDTO answerDTO, HttpServletRequest request) {
        // 尝试获取登录用户ID（可能为null，表示匿名用户）
        Long userId = null;
        try {
            userId = (Long) request.getAttribute("userId");
        } catch (Exception ignored) {
            // 匿名用户，userId为null
        }
        
        surveyService.submitAnswer(answerDTO, userId);
        return Result.success();
    }
}
