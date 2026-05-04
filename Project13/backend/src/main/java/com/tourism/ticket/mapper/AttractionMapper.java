package com.tourism.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.ticket.entity.Attraction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {
}