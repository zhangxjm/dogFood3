package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.RepairRequest;
import com.community.mapper.RepairRequestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepairRequestService {

    private final RepairRequestMapper repairRequestMapper;

    public PageResult<RepairRequest> getPage(PageQuery query, String repairType, String status, Long userId) {
        Page<RepairRequest> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<RepairRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairRequest::getDeleted, 0);
        
        if (StringUtils.hasText(repairType)) {
            wrapper.eq(RepairRequest::getRepairType, repairType);
        }
        
        if (StringUtils.hasText(status)) {
            wrapper.eq(RepairRequest::getStatus, status);
        }
        
        if (userId != null) {
            wrapper.eq(RepairRequest::getUserId, userId);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(RepairRequest::getTitle, query.getKeyword())
                    .or()
                    .like(RepairRequest::getDescription, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(RepairRequest::getCreateTime);
        
        Page<RepairRequest> result = repairRequestMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public RepairRequest getById(Long id) {
        return repairRequestMapper.selectById(id);
    }

    public boolean create(RepairRequest request) {
        request.setStatus("pending");
        return repairRequestMapper.insert(request) > 0;
    }

    public boolean update(RepairRequest request) {
        return repairRequestMapper.updateById(request) > 0;
    }

    public boolean assign(Long id, Long handlerId, String handlerName, String handlerPhone) {
        RepairRequest request = repairRequestMapper.selectById(id);
        if (request == null || !"pending".equals(request.getStatus())) {
            return false;
        }
        request.setHandlerId(handlerId);
        request.setHandlerName(handlerName);
        request.setHandlerPhone(handlerPhone);
        request.setStatus("assigned");
        return repairRequestMapper.updateById(request) > 0;
    }

    public boolean process(Long id, Long handlerId) {
        RepairRequest request = repairRequestMapper.selectById(id);
        if (request == null || !"assigned".equals(request.getStatus())) {
            return false;
        }
        request.setStatus("processing");
        request.setHandleTime(LocalDateTime.now());
        return repairRequestMapper.updateById(request) > 0;
    }

    public boolean complete(Long id, String handleDescription, String handleImages, 
            java.math.BigDecimal cost, Integer rating, String comment) {
        RepairRequest request = repairRequestMapper.selectById(id);
        if (request == null) {
            return false;
        }
        if (!"processing".equals(request.getStatus())) {
            return false;
        }
        request.setHandleDescription(handleDescription);
        request.setHandleImages(handleImages);
        request.setCost(cost);
        request.setRating(rating);
        request.setComment(comment);
        request.setStatus("completed");
        return repairRequestMapper.updateById(request) > 0;
    }

    public boolean close(Long id) {
        RepairRequest request = new RepairRequest();
        request.setId(id);
        request.setStatus("closed");
        return repairRequestMapper.updateById(request) > 0;
    }

    public boolean deleteById(Long id) {
        RepairRequest request = new RepairRequest();
        request.setId(id);
        request.setDeleted(1);
        return repairRequestMapper.updateById(request) > 0;
    }
}
