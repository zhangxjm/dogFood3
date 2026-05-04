package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.ResidentInfo;
import com.community.mapper.ResidentInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResidentInfoService {

    private final ResidentInfoMapper residentInfoMapper;

    public PageResult<ResidentInfo> getPage(PageQuery query, Long buildingId, Integer status) {
        Page<ResidentInfo> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<ResidentInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResidentInfo::getDeleted, 0);
        
        if (buildingId != null) {
            wrapper.eq(ResidentInfo::getBuildingId, buildingId);
        }
        
        if (status != null) {
            wrapper.eq(ResidentInfo::getStatus, status);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(ResidentInfo::getResidentName, query.getKeyword())
                    .or()
                    .like(ResidentInfo::getPhone, query.getKeyword())
                    .or()
                    .like(ResidentInfo::getRoomNo, query.getKeyword())
                    .or()
                    .like(ResidentInfo::getIdCard, query.getKeyword())
            );
        }
        
        wrapper.orderByAsc(ResidentInfo::getBuildingId)
               .orderByAsc(ResidentInfo::getUnitNo)
               .orderByAsc(ResidentInfo::getRoomNo);
        
        Page<ResidentInfo> result = residentInfoMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public ResidentInfo getById(Long id) {
        return residentInfoMapper.selectById(id);
    }

    public boolean create(ResidentInfo residentInfo) {
        residentInfo.setStatus(1);
        return residentInfoMapper.insert(residentInfo) > 0;
    }

    public boolean update(ResidentInfo residentInfo) {
        return residentInfoMapper.updateById(residentInfo) > 0;
    }

    public boolean deleteById(Long id) {
        ResidentInfo residentInfo = new ResidentInfo();
        residentInfo.setId(id);
        residentInfo.setDeleted(1);
        return residentInfoMapper.updateById(residentInfo) > 0;
    }

    public boolean moveOut(Long id) {
        ResidentInfo residentInfo = new ResidentInfo();
        residentInfo.setId(id);
        residentInfo.setStatus(0);
        return residentInfoMapper.updateById(residentInfo) > 0;
    }
}
