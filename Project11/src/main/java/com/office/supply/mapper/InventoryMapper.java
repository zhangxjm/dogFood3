package com.office.supply.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.office.supply.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
}