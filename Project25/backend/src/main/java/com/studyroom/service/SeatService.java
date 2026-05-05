package com.studyroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.common.Result;
import com.studyroom.entity.Seat;
import com.studyroom.mapper.SeatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatMapper seatMapper;

    public Result<List<Seat>> getAllSeats(Integer floor, String area, String type) {
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        
        if (floor != null) {
            queryWrapper.eq(Seat::getFloor, floor);
        }
        if (area != null && !area.isEmpty()) {
            queryWrapper.eq(Seat::getArea, area);
        }
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq(Seat::getType, type);
        }
        
        queryWrapper.orderByAsc(Seat::getFloor).orderByAsc(Seat::getSeatNumber);
        List<Seat> seats = seatMapper.selectList(queryWrapper);
        
        return Result.success(seats);
    }

    public Result<Seat> getSeatById(Long id) {
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            return Result.error("座位不存在");
        }
        return Result.success(seat);
    }

    @Transactional
    public Result<Seat> createSeat(Seat seat) {
        LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seat::getSeatNumber, seat.getSeatNumber());
        Seat existingSeat = seatMapper.selectOne(queryWrapper);
        
        if (existingSeat != null) {
            return Result.error("座位编号已存在");
        }
        
        seat.setCreatedAt(LocalDateTime.now());
        seat.setUpdatedAt(LocalDateTime.now());
        seat.setStatus(1);
        
        seatMapper.insert(seat);
        return Result.success("座位创建成功", seat);
    }

    @Transactional
    public Result<Seat> updateSeat(Long id, Seat seat) {
        Seat existingSeat = seatMapper.selectById(id);
        if (existingSeat == null) {
            return Result.error("座位不存在");
        }
        
        if (seat.getSeatNumber() != null && !seat.getSeatNumber().equals(existingSeat.getSeatNumber())) {
            LambdaQueryWrapper<Seat> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Seat::getSeatNumber, seat.getSeatNumber());
            Seat duplicateSeat = seatMapper.selectOne(queryWrapper);
            if (duplicateSeat != null) {
                return Result.error("座位编号已存在");
            }
        }
        
        seat.setId(id);
        seat.setUpdatedAt(LocalDateTime.now());
        seatMapper.updateById(seat);
        
        return Result.success("座位更新成功", seatMapper.selectById(id));
    }

    @Transactional
    public Result<Void> deleteSeat(Long id) {
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            return Result.error("座位不存在");
        }
        
        seatMapper.deleteById(id);
        return Result.success();
    }

    @Transactional
    public Result<Seat> updateSeatStatus(Long id, Integer status) {
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            return Result.error("座位不存在");
        }
        
        seat.setStatus(status);
        seat.setUpdatedAt(LocalDateTime.now());
        seatMapper.updateById(seat);
        
        return Result.success("状态更新成功", seat);
    }
}
