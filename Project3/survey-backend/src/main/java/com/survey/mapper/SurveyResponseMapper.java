package com.survey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.survey.entity.SurveyResponse;
import org.apache.ibatis.annotations.Mapper;

/**
 * 问卷回答Mapper接口
 */
@Mapper
public interface SurveyResponseMapper extends BaseMapper<SurveyResponse> {
}
