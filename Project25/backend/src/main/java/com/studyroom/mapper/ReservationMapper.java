package com.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studyroom.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
    
    @Select("SELECT r.*, u.username, s.seat_number, t.slot_name " +
            "FROM reservations r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE r.deleted = 0 " +
            "ORDER BY r.created_at DESC")
    List<Reservation> selectAllWithDetails();
    
    @Select("SELECT r.*, u.username, s.seat_number, t.slot_name " +
            "FROM reservations r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE r.user_id = #{userId} AND r.deleted = 0 " +
            "ORDER BY r.created_at DESC")
    List<Reservation> selectByUserIdWithDetails(@Param("userId") Long userId);
    
    @Select("SELECT r.*, u.username, s.seat_number, t.slot_name " +
            "FROM reservations r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE r.id = #{id} AND r.deleted = 0")
    Reservation selectByIdWithDetails(@Param("id") Long id);
    
    @Select("SELECT COUNT(*) FROM reservations " +
            "WHERE seat_id = #{seatId} " +
            "AND slot_id = #{slotId} " +
            "AND reservation_date = #{reservationDate} " +
            "AND status IN ('PENDING', 'APPROVED') " +
            "AND deleted = 0")
    int countConflictingReservations(@Param("seatId") Long seatId,
                                      @Param("slotId") Long slotId,
                                      @Param("reservationDate") LocalDate reservationDate);
    
    @Select("SELECT COUNT(*) FROM reservations " +
            "WHERE user_id = #{userId} " +
            "AND reservation_date = #{reservationDate} " +
            "AND slot_id = #{slotId} " +
            "AND status IN ('PENDING', 'APPROVED') " +
            "AND deleted = 0")
    int countUserSameSlotReservations(@Param("userId") Long userId,
                                        @Param("reservationDate") LocalDate reservationDate,
                                        @Param("slotId") Long slotId);
}
