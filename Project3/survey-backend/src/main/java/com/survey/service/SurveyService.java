package com.survey.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.survey.dto.AnswerDTO;
import com.survey.dto.SurveyDTO;
import com.survey.entity.Survey;

import java.util.Map;

/**
 * 问卷服务接口
 */
public interface SurveyService extends IService<Survey> {

    /**
     * 创建/更新问卷
     * @param surveyDTO 问卷参数
     * @param userId 创建者ID
     * @param username 创建者名称
     * @return 问卷ID
     */
    Long saveSurvey(SurveyDTO surveyDTO, Long userId, String username);

    /**
     * 发布问卷
     * @param surveyId 问卷ID
     * @param userId 操作人ID
     */
    void publishSurvey(Long surveyId, Long userId);

    /**
     * 关闭问卷
     * @param surveyId 问卷ID
     * @param userId 操作人ID
     */
    void closeSurvey(Long surveyId, Long userId);

    /**
     * 删除问卷
     * @param surveyId 问卷ID
     * @param userId 操作人ID
     * @param isAdmin 是否管理员
     */
    void deleteSurvey(Long surveyId, Long userId, boolean isAdmin);

    /**
     * 获取我创建的问卷列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<Survey> getMySurveys(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取所有问卷（管理员）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<Survey> getAllSurveys(Integer pageNum, Integer pageSize);

    /**
     * 获取公开问卷详情（用于填写）
     * @param surveyId 问卷ID
     * @return 问卷详情
     */
    Survey getPublicSurvey(Long surveyId);

    /**
     * 获取问卷详情（包含统计数据）
     * @param surveyId 问卷ID
     * @param userId 操作人ID
     * @param isAdmin 是否管理员
     * @return 问卷详情
     */
    Survey getSurveyDetail(Long surveyId, Long userId, boolean isAdmin);

    /**
     * 获取问卷统计数据
     * @param surveyId 问卷ID
     * @return 统计数据
     */
    Map<String, Object> getSurveyStatistics(Long surveyId);

    /**
     * 提交问卷回答
     * @param answerDTO 回答参数
     * @param userId 回答者ID（未登录为null）
     */
    void submitAnswer(AnswerDTO answerDTO, Long userId);

    /**
     * 获取我已填的问卷列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<Survey> getAnsweredSurveys(Long userId, Integer pageNum, Integer pageSize);
}
