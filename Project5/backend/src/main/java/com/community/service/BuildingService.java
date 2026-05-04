package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.Building;
import com.community.entity.ResidentInfo;
import com.community.mapper.BuildingMapper;
import com.community.mapper.ResidentInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildingService {

    private final BuildingMapper buildingMapper;
    private final ResidentInfoMapper residentInfoMapper;

    public PageResult<Building> getPage(PageQuery query) {
        Page<Building> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Building::getDeleted, 0);
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Building::getBuildingName, query.getKeyword())
                    .or()
                    .like(Building::getBuildingNo, query.getKeyword())
            );
        }
        
        wrapper.orderByAsc(Building::getBuildingNo);
        
        Page<Building> result = buildingMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public List<Building> getAll() {
        return buildingMapper.selectList(
                new LambdaQueryWrapper<Building>()
                        .eq(Building::getDeleted, 0)
                        .orderByAsc(Building::getBuildingNo)
        );
    }

    public Building getById(Long id) {
        return buildingMapper.selectById(id);
    }

    public boolean create(Building building) {
        return buildingMapper.insert(building) > 0;
    }

    public boolean update(Building building) {
        return buildingMapper.updateById(building) > 0;
    }

    public boolean deleteById(Long id) {
        Long residentCount = residentInfoMapper.selectCount(
                new LambdaQueryWrapper<ResidentInfo>()
                        .eq(ResidentInfo::getBuildingId, id)
                        .eq(ResidentInfo::getStatus, 1)
                        .eq(ResidentInfo::getDeleted, 0)
        );
        
        if (residentCount > 0) {
            return false;
        }
        
        Building building = new Building();
        building.setId(id);
        building.setDeleted(1);
        return buildingMapper.updateById(building) > 0;
    }
}
