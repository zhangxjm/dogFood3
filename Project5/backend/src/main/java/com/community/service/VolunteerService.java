package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.VolunteerInfo;
import com.community.entity.VolunteerServiceRecord;
import com.community.mapper.VolunteerInfoMapper;
import com.community.mapper.VolunteerServiceRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VolunteerService {

    private final VolunteerInfoMapper volunteerInfoMapper;
    private final VolunteerServiceRecordMapper serviceRecordMapper;

    public PageResult<VolunteerInfo> getPage(PageQuery query, Integer status) {
        Page<VolunteerInfo> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<VolunteerInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VolunteerInfo::getDeleted, 0);
        
        if (status != null) {
            wrapper.eq(VolunteerInfo::getStatus, status);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(VolunteerInfo::getVolunteerName, query.getKeyword())
                    .or()
                    .like(VolunteerInfo::getVolunteerCode, query.getKeyword())
                    .or()
                    .like(VolunteerInfo::getPhone, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(VolunteerInfo::getCreateTime);
        
        Page<VolunteerInfo> result = volunteerInfoMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public VolunteerInfo getById(Long id) {
        return volunteerInfoMapper.selectById(id);
    }

    public VolunteerInfo getByUserId(Long userId) {
        return volunteerInfoMapper.selectOne(
                new LambdaQueryWrapper<VolunteerInfo>()
                        .eq(VolunteerInfo::getUserId, userId)
                        .eq(VolunteerInfo::getDeleted, 0)
        );
    }

    public boolean apply(VolunteerInfo volunteerInfo) {
        String yearMonth = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Long count = volunteerInfoMapper.selectCount(
                new LambdaQueryWrapper<VolunteerInfo>()
                        .likeRight(VolunteerInfo::getVolunteerCode, "VOL" + yearMonth)
        );
        String volunteerCode = "VOL" + yearMonth + String.format("%04d", count + 1);
        volunteerInfo.setVolunteerCode(volunteerCode);
        volunteerInfo.setStatus(0);
        volunteerInfo.setTotalServiceHours(0);
        volunteerInfo.setTotalServiceCount(0);
        volunteerInfo.setRating(5);
        volunteerInfo.setApplyTime(LocalDateTime.now());
        return volunteerInfoMapper.insert(volunteerInfo) > 0;
    }

    @Transactional
    public boolean audit(Long id, Long auditUserId, Integer status, String auditRemark) {
        VolunteerInfo volunteer = volunteerInfoMapper.selectById(id);
        if (volunteer == null) {
            return false;
        }
        volunteer.setStatus(status);
        volunteer.setAuditUserId(auditUserId);
        volunteer.setAuditTime(LocalDateTime.now());
        volunteer.setAuditRemark(auditRemark);
        return volunteerInfoMapper.updateById(volunteer) > 0;
    }

    public boolean update(VolunteerInfo volunteerInfo) {
        return volunteerInfoMapper.updateById(volunteerInfo) > 0;
    }

    public PageResult<VolunteerServiceRecord> getServiceRecords(PageQuery query, Long volunteerId) {
        Page<VolunteerServiceRecord> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<VolunteerServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VolunteerServiceRecord::getDeleted, 0);
        
        if (volunteerId != null) {
            wrapper.eq(VolunteerServiceRecord::getVolunteerId, volunteerId);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(VolunteerServiceRecord::getActivityName, query.getKeyword())
                    .or()
                    .like(VolunteerServiceRecord::getServiceContent, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(VolunteerServiceRecord::getServiceDate)
               .orderByDesc(VolunteerServiceRecord::getCreateTime);
        
        Page<VolunteerServiceRecord> result = serviceRecordMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    @Transactional
    public boolean addServiceRecord(VolunteerServiceRecord record) {
        record.setStatus(0);
        if (serviceRecordMapper.insert(record) > 0) {
            VolunteerInfo volunteer = volunteerInfoMapper.selectById(record.getVolunteerId());
            if (volunteer != null) {
                volunteer.setTotalServiceCount(volunteer.getTotalServiceCount() + 1);
                volunteer.setTotalServiceHours(volunteer.getTotalServiceHours() + 
                        (record.getServiceHours() != null ? record.getServiceHours() : 0));
                volunteerInfoMapper.updateById(volunteer);
            }
            return true;
        }
        return false;
    }

    @Transactional
    public boolean confirmServiceRecord(Long recordId, Long confirmUserId) {
        VolunteerServiceRecord record = serviceRecordMapper.selectById(recordId);
        if (record == null) {
            return false;
        }
        record.setStatus(1);
        record.setConfirmUserId(confirmUserId);
        record.setConfirmTime(LocalDateTime.now());
        return serviceRecordMapper.updateById(record) > 0;
    }
}
