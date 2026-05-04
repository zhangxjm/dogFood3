package com.tourism.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.ticket.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}