package com.survey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.survey.entity.Survey;
import org.apache.ibatis.annotations.Mapper;

/**
 * 问卷Mapper接口
 */
@Mapper
public interface SurveyMapper extends BaseMapper<Survey> {
}
