package com.studyroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.common.Result;
import com.studyroom.dto.ReservationRequest;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.Seat;
import com.studyroom.entity.TimeSlot;
import com.studyroom.entity.User;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.mapper.SeatMapper;
import com.studyroom.mapper.TimeSlotMapper;
import com.studyroom.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final UserMapper userMapper;
    private final SeatMapper seatMapper;
    private final TimeSlotMapper timeSlotMapper;
    private final OrderService orderService;

    public Result<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationMapper.selectAllWithDetails();
        return Result.success(reservations);
    }

    public Result<List<Reservation>> getUserReservations(String username) {
        LambdaQueryWrapper<User> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(User::getUsername, username);
        User user = userMapper.selectOne(userQuery);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        List<Reservation> reservations = reservationMapper.selectByUserIdWithDetails(user.getId());
        return Result.success(reservations);
    }

    public Result<Reservation> getReservationById(Long id) {
        Reservation reservation = reservationMapper.selectByIdWithDetails(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        return Result.success(reservation);
    }

    @Transactional
    public Result<Reservation> createReservation(String username, ReservationRequest request) {
        LambdaQueryWrapper<User> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(User::getUsername, username);
        User user = userMapper.selectOne(userQuery);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Seat seat = seatMapper.selectById(request.getSeatId());
        if (seat == null) {
            return Result.error("座位不存在");
        }
        if (seat.getStatus() != 1) {
            return Result.error("该座位不可用");
        }
        
        TimeSlot slot = timeSlotMapper.selectById(request.getSlotId());
        if (slot == null) {
            return Result.error("时段不存在");
        }
        if (slot.getStatus() != 1) {
            return Result.error("该时段不可用");
        }
        
        if (request.getReservationDate().isBefore(LocalDate.now())) {
            return Result.error("预约日期不能早于今天");
        }
        
        int conflictingSeats = reservationMapper.countConflictingReservations(
            request.getSeatId(),
            request.getSlotId(),
            request.getReservationDate()
        );
        
        if (conflictingSeats > 0) {
            return Result.error("该座位在此时段已被预约");
        }
        
        int userSameSlotReservations = reservationMapper.countUserSameSlotReservations(
            user.getId(),
            request.getReservationDate(),
            request.getSlotId()
        );
        
        if (userSameSlotReservations > 0) {
            return Result.error("您已在该时段预约了其他座位");
        }
        
        Reservation reservation = new Reservation();
        reservation.setUserId(user.getId());
        reservation.setSeatId(request.getSeatId());
        reservation.setSlotId(request.getSlotId());
        reservation.setReservationDate(request.getReservationDate());
        reservation.setNotes(request.getNotes());
        reservation.setStatus("PENDING");
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setUpdatedAt(LocalDateTime.now());
        
        reservationMapper.insert(reservation);
        
        orderService.createOrder(reservation);
        
        Reservation result = reservationMapper.selectByIdWithDetails(reservation.getId());
        return Result.success("预约成功", result);
    }

    @Transactional
    public Result<Reservation> cancelReservation(Long id, String username) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        LambdaQueryWrapper<User> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(User::getUsername, username);
        User user = userMapper.selectOne(userQuery);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!user.getRole().equals("ADMIN") && !reservation.getUserId().equals(user.getId())) {
            return Result.error("无权取消该预约");
        }
        
        if (!reservation.getStatus().equals("PENDING") && !reservation.getStatus().equals("APPROVED")) {
            return Result.error("该预约状态不可取消");
        }
        
        reservation.setStatus("CANCELLED");
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        
        orderService.cancelOrderByReservationId(id);
        
        return Result.success("取消成功", reservationMapper.selectByIdWithDetails(id));
    }

    @Transactional
    public Result<Reservation> approveReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        if (!reservation.getStatus().equals("PENDING")) {
            return Result.error("只能审核待处理的预约");
        }
        
        reservation.setStatus("APPROVED");
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        
        return Result.success("审核通过", reservationMapper.selectByIdWithDetails(id));
    }

    @Transactional
    public Result<Reservation> rejectReservation(Long id, String reason) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        
        if (!reservation.getStatus().equals("PENDING")) {
            return Result.error("只能审核待处理的预约");
        }
        
        reservation.setStatus("REJECTED");
        reservation.setUpdatedAt(LocalDateTime.now());
        if (reason != null && !reason.isEmpty()) {
            reservation.setNotes(reservation.getNotes() == null ? reason : reservation.getNotes() + " | 拒绝原因: " + reason);
        }
        reservationMapper.updateById(reservation);
        
        orderService.cancelOrderByReservationId(id);
        
        return Result.success("已拒绝", reservationMapper.selectByIdWithDetails(id));
    }
}
