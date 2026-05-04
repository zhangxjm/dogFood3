package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.NeighborhoodHelp;
import com.community.mapper.NeighborhoodHelpMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NeighborhoodHelpService {

    private final NeighborhoodHelpMapper neighborhoodHelpMapper;

    public PageResult<NeighborhoodHelp> getPage(PageQuery query, String helpType, String status) {
        Page<NeighborhoodHelp> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<NeighborhoodHelp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NeighborhoodHelp::getDeleted, 0);
        
        if (StringUtils.hasText(helpType)) {
            wrapper.eq(NeighborhoodHelp::getHelpType, helpType);
        }
        
        if (StringUtils.hasText(status)) {
            wrapper.eq(NeighborhoodHelp::getStatus, status);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(NeighborhoodHelp::getTitle, query.getKeyword())
                    .or()
                    .like(NeighborhoodHelp::getContent, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(NeighborhoodHelp::getCreateTime);
        
        Page<NeighborhoodHelp> result = neighborhoodHelpMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public List<NeighborhoodHelp> getLatest(int limit) {
        return neighborhoodHelpMapper.selectList(
                new LambdaQueryWrapper<NeighborhoodHelp>()
                        .eq(NeighborhoodHelp::getDeleted, 0)
                        .in(NeighborhoodHelp::getStatus, "published", "helping")
                        .orderByDesc(NeighborhoodHelp::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    public NeighborhoodHelp getById(Long id) {
        NeighborhoodHelp help = neighborhoodHelpMapper.selectById(id);
        if (help != null && help.getViewCount() != null) {
            help.setViewCount(help.getViewCount() + 1);
            neighborhoodHelpMapper.updateById(help);
        }
        return help;
    }

    public boolean create(NeighborhoodHelp help) {
        help.setStatus("published");
        help.setViewCount(0);
        return neighborhoodHelpMapper.insert(help) > 0;
    }

    public boolean update(NeighborhoodHelp help) {
        return neighborhoodHelpMapper.updateById(help) > 0;
    }

    public boolean deleteById(Long id, Long userId) {
        NeighborhoodHelp help = neighborhoodHelpMapper.selectById(id);
        if (help == null) {
            return false;
        }
        if (!help.getUserId().equals(userId)) {
            return false;
        }
        help.setDeleted(1);
        return neighborhoodHelpMapper.updateById(help) > 0;
    }

    public boolean accept(Long id, Long helperId, String helperName, String helperPhone) {
        NeighborhoodHelp help = neighborhoodHelpMapper.selectById(id);
        if (help == null || !"published".equals(help.getStatus())) {
            return false;
        }
        help.setHelperId(helperId);
        help.setHelperName(helperName);
        help.setHelperPhone(helperPhone);
        help.setAcceptTime(LocalDateTime.now());
        help.setStatus("helping");
        return neighborhoodHelpMapper.updateById(help) > 0;
    }

    public boolean complete(Long id, Long userId, Integer rating, String comment) {
        NeighborhoodHelp help = neighborhoodHelpMapper.selectById(id);
        if (help == null || !"helping".equals(help.getStatus())) {
            return false;
        }
        if (!help.getUserId().equals(userId)) {
            return false;
        }
        help.setCompleteTime(LocalDateTime.now());
        help.setRating(rating);
        help.setComment(comment);
        help.setStatus("completed");
        return neighborhoodHelpMapper.updateById(help) > 0;
    }

    public boolean cancel(Long id, Long userId) {
        NeighborhoodHelp help = neighborhoodHelpMapper.selectById(id);
        if (help == null) {
            return false;
        }
        if (!help.getUserId().equals(userId) && !help.getHelperId().equals(userId)) {
            return false;
        }
        help.setStatus("cancelled");
        return neighborhoodHelpMapper.updateById(help) > 0;
    }
}
