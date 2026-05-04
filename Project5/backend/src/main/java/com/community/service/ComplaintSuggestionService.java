package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.ComplaintSuggestion;
import com.community.mapper.ComplaintSuggestionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintSuggestionService {

    private final ComplaintSuggestionMapper complaintSuggestionMapper;

    public PageResult<ComplaintSuggestion> getPage(PageQuery query, String type, String status, Long userId) {
        Page<ComplaintSuggestion> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<ComplaintSuggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ComplaintSuggestion::getDeleted, 0);
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(ComplaintSuggestion::getType, type);
        }
        
        if (StringUtils.hasText(status)) {
            wrapper.eq(ComplaintSuggestion::getStatus, status);
        }
        
        if (userId != null) {
            wrapper.eq(ComplaintSuggestion::getUserId, userId);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(ComplaintSuggestion::getTitle, query.getKeyword())
                    .or()
                    .like(ComplaintSuggestion::getContent, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(ComplaintSuggestion::getCreateTime);
        
        Page<ComplaintSuggestion> result = complaintSuggestionMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public ComplaintSuggestion getById(Long id) {
        return complaintSuggestionMapper.selectById(id);
    }

    public boolean create(ComplaintSuggestion cs) {
        cs.setStatus("pending");
        return complaintSuggestionMapper.insert(cs) > 0;
    }

    public boolean update(ComplaintSuggestion cs) {
        return complaintSuggestionMapper.updateById(cs) > 0;
    }

    public boolean process(Long id) {
        ComplaintSuggestion cs = complaintSuggestionMapper.selectById(id);
        if (cs == null || !"pending".equals(cs.getStatus())) {
            return false;
        }
        cs.setStatus("processing");
        return complaintSuggestionMapper.updateById(cs) > 0;
    }

    public boolean reply(Long id, Long handlerId, String handlerName, String replyContent) {
        ComplaintSuggestion cs = complaintSuggestionMapper.selectById(id);
        if (cs == null) {
            return false;
        }
        cs.setHandlerId(handlerId);
        cs.setHandlerName(handlerName);
        cs.setReplyContent(replyContent);
        cs.setReplyTime(LocalDateTime.now());
        cs.setStatus("replied");
        return complaintSuggestionMapper.updateById(cs) > 0;
    }

    public boolean feedback(Long id, Long userId, Integer isSatisfied, String satisfactionFeedback) {
        ComplaintSuggestion cs = complaintSuggestionMapper.selectById(id);
        if (cs == null) {
            return false;
        }
        if (!cs.getUserId().equals(userId)) {
            return false;
        }
        cs.setIsSatisfied(isSatisfied);
        cs.setSatisfactionFeedback(satisfactionFeedback);
        cs.setStatus("closed");
        return complaintSuggestionMapper.updateById(cs) > 0;
    }

    public boolean deleteById(Long id) {
        ComplaintSuggestion cs = new ComplaintSuggestion();
        cs.setId(id);
        cs.setDeleted(1);
        return complaintSuggestionMapper.updateById(cs) > 0;
    }
}
