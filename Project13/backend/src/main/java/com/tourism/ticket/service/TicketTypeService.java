package com.tourism.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.Attraction;
import com.tourism.ticket.entity.TicketType;
import com.tourism.ticket.mapper.AttractionMapper;
import com.tourism.ticket.mapper.TicketTypeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketTypeService {

    private final TicketTypeMapper ticketTypeMapper;
    private final AttractionMapper attractionMapper;

    public Result<List<TicketType>> listByAttraction(Long attractionId) {
        List<TicketType> list = ticketTypeMapper.selectList(
                new LambdaQueryWrapper<TicketType>()
                        .eq(TicketType::getAttractionId, attractionId)
                        .eq(TicketType::getStatus, 1)
                        .eq(TicketType::getDeleted, 0)
                        .orderByAsc(TicketType::getSort)
        );
        return Result.success(list);
    }

    public Result<PageResult<TicketType>> page(Long current, Long size, Long attractionId) {
        Page<TicketType> page = new Page<>(current, size);
        LambdaQueryWrapper<TicketType> wrapper = new LambdaQueryWrapper<TicketType>()
                .eq(attractionId != null, TicketType::getAttractionId, attractionId)
                .eq(TicketType::getDeleted, 0)
                .orderByAsc(TicketType::getSort)
                .orderByDesc(TicketType::getCreateTime);
        
        Page<TicketType> result = ticketTypeMapper.selectPage(page, wrapper);
        
        PageResult<TicketType> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setSize(result.getSize());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setPages(result.getPages());
        
        return Result.success(pageResult);
    }

    public Result<TicketType> getById(Long id) {
        TicketType ticketType = ticketTypeMapper.selectById(id);
        if (ticketType == null || ticketType.getDeleted() == 1) {
            return Result.error("门票类型不存在");
        }
        return Result.success(ticketType);
    }

    @Transactional
    public Result<?> create(TicketType ticketType) {
        Attraction attraction = attractionMapper.selectById(ticketType.getAttractionId());
        if (attraction == null || attraction.getDeleted() == 1) {
            return Result.error("景点不存在");
        }
        
        ticketType.setCreateTime(LocalDateTime.now());
        ticketType.setUpdateTime(LocalDateTime.now());
        ticketType.setDeleted(0);
        if (ticketType.getStatus() == null) {
            ticketType.setStatus(1);
        }
        if (ticketType.getSort() == null) {
            ticketType.setSort(0);
        }
        if (ticketType.getValidDays() == null) {
            ticketType.setValidDays(1);
        }
        ticketTypeMapper.insert(ticketType);
        return Result.success();
    }

    @Transactional
    public Result<?> update(TicketType ticketType) {
        TicketType existing = ticketTypeMapper.selectById(ticketType.getId());
        if (existing == null || existing.getDeleted() == 1) {
            return Result.error("门票类型不存在");
        }
        ticketType.setUpdateTime(LocalDateTime.now());
        ticketTypeMapper.updateById(ticketType);
        return Result.success();
    }

    @Transactional
    public Result<?> delete(Long id) {
        TicketType ticketType = ticketTypeMapper.selectById(id);
        if (ticketType == null || ticketType.getDeleted() == 1) {
            return Result.error("门票类型不存在");
        }
        ticketType.setDeleted(1);
        ticketType.setUpdateTime(LocalDateTime.now());
        ticketTypeMapper.updateById(ticketType);
        return Result.success();
    }
}