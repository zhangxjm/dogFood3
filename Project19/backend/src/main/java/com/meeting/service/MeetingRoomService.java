package com.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.common.PageResult;
import com.meeting.entity.MeetingRoom;
import com.meeting.entity.MeetingReservation;
import com.meeting.exception.BusinessException;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.mapper.MeetingReservationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会议室服务
 * 
 * @author Meeting Room System
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MeetingRoomService {

    private final MeetingRoomMapper meetingRoomMapper;
    private final MeetingReservationMapper reservationMapper;

    /**
     * 分页查询会议室列表
     */
    public PageResult<MeetingRoom> list(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<MeetingRoom> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<MeetingRoom> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(MeetingRoom::getRoomName, keyword)
                   .or().like(MeetingRoom::getLocation, keyword);
        }
        if (status != null) {
            wrapper.eq(MeetingRoom::getStatus, status);
        }
        wrapper.orderByDesc(MeetingRoom::getCreateTime);
        
        Page<MeetingRoom> result = meetingRoomMapper.selectPage(page, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 获取所有可用的会议室
     */
    public List<MeetingRoom> listAvailable() {
        LambdaQueryWrapper<MeetingRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingRoom::getStatus, 1)
               .orderByAsc(MeetingRoom::getRoomName);
        return meetingRoomMapper.selectList(wrapper);
    }

    /**
     * 根据ID获取会议室详情
     */
    public MeetingRoom getById(Long id) {
        MeetingRoom room = meetingRoomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("会议室不存在");
        }
        return room;
    }

    /**
     * 新增会议室
     */
    @Transactional
    public void add(MeetingRoom room) {
        room.setStatus(1);
        meetingRoomMapper.insert(room);
        log.info("新增会议室: {}", room.getRoomName());
    }

    /**
     * 更新会议室
     */
    @Transactional
    public void update(MeetingRoom room) {
        MeetingRoom existing = getById(room.getId());
        meetingRoomMapper.updateById(room);
        log.info("更新会议室: {}", room.getRoomName());
    }

    /**
     * 删除会议室
     */
    @Transactional
    public void delete(Long id) {
        MeetingRoom room = getById(id);
        
        int count = reservationMapper.countByRoomId(id);
        if (count > 0) {
            throw new BusinessException("该会议室已有预约记录，无法删除");
        }
        
        meetingRoomMapper.deleteById(id);
        log.info("删除会议室: {}", room.getRoomName());
    }

    /**
     * 更新会议室状态
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        MeetingRoom room = getById(id);
        room.setStatus(status);
        meetingRoomMapper.updateById(room);
        log.info("更新会议室状态: {} -> {}", room.getRoomName(), status);
    }
}
