package com.studyroom.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ReservationRequest {
    @NotNull(message = "座位ID不能为空")
    private Long seatId;
    
    @NotNull(message = "时段ID不能为空")
    private Long slotId;
    
    @NotNull(message = "预约日期不能为空")
    private LocalDate reservationDate;
    
    private String notes;
}
