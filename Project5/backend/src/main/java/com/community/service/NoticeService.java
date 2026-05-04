package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.entity.Notice;
import com.community.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public PageResult<Notice> getPage(PageQuery query, String noticeType, Integer status) {
        Page<Notice> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getDeleted, 0);
        
        if (StringUtils.hasText(noticeType)) {
            wrapper.eq(Notice::getNoticeType, noticeType);
        }
        
        if (status != null) {
            wrapper.eq(Notice::getStatus, status);
        }
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(Notice::getTitle, query.getKeyword())
                    .or()
                    .like(Notice::getContent, query.getKeyword())
            );
        }
        
        wrapper.orderByDesc(Notice::getIsTop)
               .orderByDesc(Notice::getPublishTime)
               .orderByDesc(Notice::getCreateTime);
        
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }

    public List<Notice> getLatestNotices(int limit) {
        return noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>()
                        .eq(Notice::getDeleted, 0)
                        .eq(Notice::getStatus, 1)
                        .orderByDesc(Notice::getIsTop)
                        .orderByDesc(Notice::getPublishTime)
                        .last("LIMIT " + limit)
        );
    }

    public Notice getById(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice != null && notice.getViewCount() != null) {
            notice.setViewCount(notice.getViewCount() + 1);
            noticeMapper.updateById(notice);
        }
        return notice;
    }

    public boolean create(Notice notice) {
        notice.setStatus(0);
        notice.setViewCount(0);
        return noticeMapper.insert(notice) > 0;
    }

    public boolean update(Notice notice) {
        return noticeMapper.updateById(notice) > 0;
    }

    public boolean deleteById(Long id) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setDeleted(1);
        return noticeMapper.updateById(notice) > 0;
    }

    public boolean publish(Long id, Long publisherId, String publisherName) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return false;
        }
        notice.setStatus(1);
        notice.setPublisherId(publisherId);
        notice.setPublisherName(publisherName);
        notice.setPublishTime(LocalDateTime.now());
        return noticeMapper.updateById(notice) > 0;
    }

    public boolean offline(Long id) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setStatus(2);
        return noticeMapper.updateById(notice) > 0;
    }

    public boolean updateTop(Long id, Integer isTop) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setIsTop(isTop);
        return noticeMapper.updateById(notice) > 0;
    }
}
