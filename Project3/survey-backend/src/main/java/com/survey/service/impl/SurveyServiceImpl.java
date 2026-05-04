package com.survey.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.survey.common.BusinessException;
import com.survey.dto.AnswerDTO;
import com.survey.dto.SurveyDTO;
import com.survey.entity.Survey;
import com.survey.entity.SurveyResponse;
import com.survey.mapper.SurveyMapper;
import com.survey.mapper.SurveyResponseMapper;
import com.survey.service.SurveyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 问卷服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SurveyServiceImpl extends ServiceImpl<SurveyMapper, Survey> implements SurveyService {

    private final SurveyResponseMapper responseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveSurvey(SurveyDTO surveyDTO, Long userId, String username) {
        Survey survey;
        
        if (surveyDTO.getId() != null) {
            // 更新问卷
            survey = getById(surveyDTO.getId());
            if (survey == null) {
                throw new BusinessException("问卷不存在");
            }
            // 校验权限
            if (!userId.equals(survey.getCreatorId())) {
                throw new BusinessException("无权修改此问卷");
            }
            // 已发布的问卷不允许修改
            if ("published".equals(survey.getStatus())) {
                throw new BusinessException("问卷已发布，无法修改");
            }
        } else {
            // 创建新问卷
            survey = new Survey();
            survey.setCreatorId(userId);
            survey.setCreatorName(username);
            survey.setStatus("draft");
            survey.setVisitCount(0);
            survey.setAnswerCount(0);
        }
        
        // 更新基本信息
        survey.setTitle(surveyDTO.getTitle());
        survey.setDescription(surveyDTO.getDescription());
        
        // 序列化问题为JSON
        if (surveyDTO.getQuestions() != null) {
            String questionsJson = JSON.toJSONString(surveyDTO.getQuestions());
            survey.setQuestions(questionsJson);
        }
        
        saveOrUpdate(survey);
        log.info("问卷保存成功: {}", survey.getId());
        
        return survey.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishSurvey(Long surveyId, Long userId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 校验权限
        if (!userId.equals(survey.getCreatorId())) {
            throw new BusinessException("无权发布此问卷");
        }
        
        // 检查问卷状态
        if ("published".equals(survey.getStatus())) {
            throw new BusinessException("问卷已发布");
        }
        
        // 检查是否有问题
        if (!StringUtils.hasText(survey.getQuestions())) {
            throw new BusinessException("问卷未设置任何问题，无法发布");
        }
        
        survey.setStatus("published");
        updateById(survey);
        log.info("问卷发布成功: {}", surveyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeSurvey(Long surveyId, Long userId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 校验权限
        if (!userId.equals(survey.getCreatorId())) {
            throw new BusinessException("无权关闭此问卷");
        }
        
        // 检查问卷状态
        if ("closed".equals(survey.getStatus())) {
            throw new BusinessException("问卷已关闭");
        }
        
        survey.setStatus("closed");
        updateById(survey);
        log.info("问卷关闭成功: {}", surveyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSurvey(Long surveyId, Long userId, boolean isAdmin) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 校验权限：管理员或创建者
        if (!isAdmin && !userId.equals(survey.getCreatorId())) {
            throw new BusinessException("无权删除此问卷");
        }
        
        // 逻辑删除
        removeById(surveyId);
        log.info("问卷删除成功: {}", surveyId);
    }

    @Override
    public Page<Survey> getMySurveys(Long userId, Integer pageNum, Integer pageSize) {
        Page<Survey> page = new Page<>(pageNum, pageSize);
        return page(page, new LambdaQueryWrapper<Survey>()
                .eq(Survey::getCreatorId, userId)
                .orderByDesc(Survey::getCreateTime));
    }

    @Override
    public Page<Survey> getAllSurveys(Integer pageNum, Integer pageSize) {
        Page<Survey> page = new Page<>(pageNum, pageSize);
        return page(page, new LambdaQueryWrapper<Survey>()
                .orderByDesc(Survey::getCreateTime));
    }

    @Override
    public Survey getPublicSurvey(Long surveyId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 检查问卷状态
        if (!"published".equals(survey.getStatus())) {
            throw new BusinessException("问卷未发布或已关闭");
        }
        
        // 增加访问次数
        survey.setVisitCount(survey.getVisitCount() + 1);
        updateById(survey);
        
        // 清除敏感信息
        survey.setCreatorId(null);
        survey.setUpdateTime(null);
        survey.setDeleted(null);
        
        return survey;
    }

    @Override
    public Survey getSurveyDetail(Long surveyId, Long userId, boolean isAdmin) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 校验权限：管理员或创建者
        if (!isAdmin && !userId.equals(survey.getCreatorId())) {
            throw new BusinessException("无权查看此问卷详情");
        }
        
        return survey;
    }

    @Override
    public Map<String, Object> getSurveyStatistics(Long surveyId) {
        Survey survey = getById(surveyId);
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("surveyId", survey.getId());
        result.put("title", survey.getTitle());
        result.put("visitCount", survey.getVisitCount());
        result.put("answerCount", survey.getAnswerCount());
        
        // 解析问卷问题
        JSONArray questions = JSON.parseArray(survey.getQuestions());
        if (questions == null || questions.isEmpty()) {
            result.put("questionStats", new ArrayList<>());
            return result;
        }
        
        // 查询所有回答
        List<SurveyResponse> responses = responseMapper.selectList(
                new LambdaQueryWrapper<SurveyResponse>()
                        .eq(SurveyResponse::getSurveyId, surveyId)
        );
        
        List<Map<String, Object>> questionStats = new ArrayList<>();
        int totalAnswers = responses.size();
        
        for (int i = 0; i < questions.size(); i++) {
            JSONObject question = questions.getJSONObject(i);
            String type = question.getString("type");
            String title = question.getString("title");
            Integer order = question.getInteger("order");
            
            Map<String, Object> qStat = new HashMap<>();
            qStat.put("order", order);
            qStat.put("title", title);
            qStat.put("type", type);
            
            if ("single".equals(type) || "multiple".equals(type)) {
                // 统计选项选择次数
                JSONArray options = question.getJSONArray("options");
                Map<String, Integer> optionCount = new LinkedHashMap<>();
                Map<String, Double> optionPercent = new LinkedHashMap<>();
                
                if (options != null) {
                    for (int j = 0; j < options.size(); j++) {
                        JSONObject opt = options.getJSONObject(j);
                        String label = opt.getString("label");
                        optionCount.put(label, 0);
                    }
                }
                
                // 遍历所有回答统计
                for (SurveyResponse resp : responses) {
                    JSONObject answers = JSON.parseObject(resp.getAnswers());
                    if (answers == null) continue;
                    
                    Object answer = answers.get(String.valueOf(order));
                    if (answer == null) continue;
                    
                    if ("single".equals(type)) {
                        // 单选
                        String selected = String.valueOf(answer);
                        if (optionCount.containsKey(selected)) {
                            optionCount.put(selected, optionCount.get(selected) + 1);
                        }
                    } else {
                        // 多选
                        JSONArray selectedArr;
                        if (answer instanceof JSONArray) {
                            selectedArr = (JSONArray) answer;
                        } else {
                            selectedArr = JSON.parseArray(String.valueOf(answer));
                        }
                        if (selectedArr != null) {
                            for (int j = 0; j < selectedArr.size(); j++) {
                                String selected = selectedArr.getString(j);
                                if (optionCount.containsKey(selected)) {
                                    optionCount.put(selected, optionCount.get(selected) + 1);
                                }
                            }
                        }
                    }
                }
                
                // 计算百分比
                for (Map.Entry<String, Integer> entry : optionCount.entrySet()) {
                    double percent = totalAnswers > 0 ? 
                            Math.round((entry.getValue() * 100.0 / totalAnswers) * 100.0) / 100.0 : 0.0;
                    optionPercent.put(entry.getKey(), percent);
                }
                
                qStat.put("optionCount", optionCount);
                qStat.put("optionPercent", optionPercent);
                qStat.put("totalAnswers", totalAnswers);
            } else if ("fill".equals(type)) {
                // 填空题，收集所有回答
                List<String> fillAnswers = new ArrayList<>();
                for (SurveyResponse resp : responses) {
                    JSONObject answers = JSON.parseObject(resp.getAnswers());
                    if (answers == null) continue;
                    
                    Object answer = answers.get(String.valueOf(order));
                    if (answer != null && StringUtils.hasText(String.valueOf(answer))) {
                        fillAnswers.add(String.valueOf(answer));
                    }
                }
                qStat.put("answers", fillAnswers);
                qStat.put("answerCount", fillAnswers.size());
            }
            
            questionStats.add(qStat);
        }
        
        result.put("questionStats", questionStats);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAnswer(AnswerDTO answerDTO, Long userId) {
        Survey survey = getById(answerDTO.getSurveyId());
        if (survey == null) {
            throw new BusinessException("问卷不存在");
        }
        
        // 检查问卷状态
        if (!"published".equals(survey.getStatus())) {
            throw new BusinessException("问卷未发布或已关闭");
        }
        
        // 解析问题进行校验
        JSONArray questions = JSON.parseArray(survey.getQuestions());
        if (questions != null && !questions.isEmpty()) {
            for (int i = 0; i < questions.size(); i++) {
                JSONObject question = questions.getJSONObject(i);
                Boolean required = question.getBoolean("required");
                Integer order = question.getInteger("order");
                String title = question.getString("title");
                
                // 校验必填项
                if (Boolean.TRUE.equals(required)) {
                    Object answer = answerDTO.getAnswers() != null ? 
                            answerDTO.getAnswers().get(order) : null;
                    
                    if (answer == null) {
                        throw new BusinessException("题目\"" + title + "\"为必填项");
                    }
                    
                    // 检查答案是否为空字符串或空数组
                    if (answer instanceof String && !StringUtils.hasText((String) answer)) {
                        throw new BusinessException("题目\"" + title + "\"为必填项");
                    }
                    
                    if (answer instanceof Collection && ((Collection<?>) answer).isEmpty()) {
                        throw new BusinessException("题目\"" + title + "\"为必填项");
                    }
                }
            }
        }
        
        // 保存回答
        SurveyResponse response = new SurveyResponse();
        response.setSurveyId(answerDTO.getSurveyId());
        response.setUserId(userId);
        response.setRespondentName(answerDTO.getRespondentName());
        response.setAnswers(JSON.toJSONString(answerDTO.getAnswers()));
        
        responseMapper.insert(response);
        
        // 更新问卷回答次数
        survey.setAnswerCount(survey.getAnswerCount() + 1);
        updateById(survey);
        
        log.info("问卷回答提交成功: surveyId={}, respondentName={}", 
                answerDTO.getSurveyId(), answerDTO.getRespondentName());
    }

    @Override
    public Page<Survey> getAnsweredSurveys(Long userId, Integer pageNum, Integer pageSize) {
        // 查询用户回答过的问卷ID列表
        List<SurveyResponse> responses = responseMapper.selectList(
                new LambdaQueryWrapper<SurveyResponse>()
                        .eq(SurveyResponse::getUserId, userId)
                        .orderByDesc(SurveyResponse::getCreateTime)
        );
        
        if (CollectionUtils.isEmpty(responses)) {
            return new Page<>();
        }
        
        // 去重获取问卷ID
        Set<Long> surveyIds = responses.stream()
                .map(SurveyResponse::getSurveyId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        
        // 查询问卷信息
        List<Survey> surveys = listByIds(surveyIds);
        
        // 按回答时间排序
        Map<Long, Survey> surveyMap = surveys.stream()
                .collect(Collectors.toMap(Survey::getId, s -> s));
        
        List<Survey> sortedSurveys = new ArrayList<>();
        for (Long id : surveyIds) {
            if (surveyMap.containsKey(id)) {
                sortedSurveys.add(surveyMap.get(id));
            }
        }
        
        // 手动分页
        Page<Survey> page = new Page<>(pageNum, pageSize);
        int start = (int) ((pageNum - 1) * pageSize);
        int end = Math.min(start + pageSize, sortedSurveys.size());
        
        if (start < sortedSurveys.size()) {
            page.setRecords(sortedSurveys.subList(start, end));
        }
        page.setTotal(sortedSurveys.size());
        page.setPages((long) Math.ceil((double) sortedSurveys.size() / pageSize));
        
        return page;
    }
}
