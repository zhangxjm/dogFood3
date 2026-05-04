package com.office.supply.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.office.supply.entity.Supply;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SupplyMapper extends BaseMapper<Supply> {
}