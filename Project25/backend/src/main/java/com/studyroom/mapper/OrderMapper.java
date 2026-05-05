package com.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studyroom.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    @Select("SELECT o.*, u.username, s.seat_number, r.reservation_date, t.slot_name " +
            "FROM orders o " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "LEFT JOIN reservations r ON o.reservation_id = r.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE o.deleted = 0 " +
            "ORDER BY o.created_at DESC")
    List<Order> selectAllWithDetails();
    
    @Select("SELECT o.*, u.username, s.seat_number, r.reservation_date, t.slot_name " +
            "FROM orders o " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "LEFT JOIN reservations r ON o.reservation_id = r.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE o.user_id = #{userId} AND o.deleted = 0 " +
            "ORDER BY o.created_at DESC")
    List<Order> selectByUserIdWithDetails(@Param("userId") Long userId);
    
    @Select("SELECT o.*, u.username, s.seat_number, r.reservation_date, t.slot_name " +
            "FROM orders o " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "LEFT JOIN reservations r ON o.reservation_id = r.id " +
            "LEFT JOIN seats s ON r.seat_id = s.id " +
            "LEFT JOIN time_slots t ON r.slot_id = t.id " +
            "WHERE o.id = #{id} AND o.deleted = 0")
    Order selectByIdWithDetails(@Param("id") Long id);
}
