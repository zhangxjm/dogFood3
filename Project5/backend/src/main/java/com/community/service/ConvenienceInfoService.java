package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.ConvenienceInfo;
import com.community.mapper.ConvenienceInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConvenienceInfoService {

    private final ConvenienceInfoMapper convenienceInfoMapper;

    public PageResult<ConvenienceInfo> getPage(PageQuery query, String infoType, Integer status) {
        Page<ConvenienceInfo> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<ConvenienceInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConvenienceInfo::getDeleted, 0);
        
        if (StringUtils.hasText(infoType)) {
            wrapper.eq(ConvenienceInfo::getInfoType, infoType);
        }
        
        if (status != null) {
            wrapper.eq(ConvenienceInfo::getStatus, status);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(ConvenienceInfo::getTitle, query.getKeyword())
                    .or()
                    .like(ConvenienceInfo::getContent, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(ConvenienceInfo::getIsTop)
               .orderByDesc(ConvenienceInfo::getPublishTime)
               .orderByDesc(ConvenienceInfo::getCreateTime);
        
        Page<ConvenienceInfo> result = convenienceInfoMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public List<ConvenienceInfo> getLatest(int limit) {
        return convenienceInfoMapper.selectList(
                new LambdaQueryWrapper<ConvenienceInfo>()
                        .eq(ConvenienceInfo::getDeleted, 0)
                        .eq(ConvenienceInfo::getStatus, 1)
                        .orderByDesc(ConvenienceInfo::getIsTop)
                        .orderByDesc(ConvenienceInfo::getPublishTime)
                        .last("LIMIT " + limit)
        );
    }

    public ConvenienceInfo getById(Long id) {
        ConvenienceInfo info = convenienceInfoMapper.selectById(id);
        if (info != null && info.getViewCount() != null) {
            info.setViewCount(info.getViewCount() + 1);
            convenienceInfoMapper.updateById(info);
        }
        return info;
    }

    public boolean create(ConvenienceInfo info) {
        info.setStatus(0);
        info.setViewCount(0);
        return convenienceInfoMapper.insert(info) > 0;
    }

    public boolean update(ConvenienceInfo info) {
        return convenienceInfoMapper.updateById(info) > 0;
    }

    public boolean deleteById(Long id) {
        ConvenienceInfo info = new ConvenienceInfo();
        info.setId(id);
        info.setDeleted(1);
        return convenienceInfoMapper.updateById(info) > 0;
    }

    public boolean publish(Long id, Long publisherId, String publisherName) {
        ConvenienceInfo info = convenienceInfoMapper.selectById(id);
        if (info == null) {
            return false;
        }
        info.setStatus(1);
        info.setPublisherId(publisherId);
        info.setPublisherName(publisherName);
        info.setPublishTime(LocalDateTime.now());
        return convenienceInfoMapper.updateById(info) > 0;
    }

    public boolean offline(Long id) {
        ConvenienceInfo info = new ConvenienceInfo();
        info.setId(id);
        info.setStatus(2);
        return convenienceInfoMapper.updateById(info) > 0;
    }

    public boolean updateTop(Long id, Integer isTop) {
        ConvenienceInfo info = new ConvenienceInfo();
        info.setId(id);
        info.setIsTop(isTop);
        return convenienceInfoMapper.updateById(info) > 0;
    }
}
