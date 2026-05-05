package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.entity.Seat;
import com.studyroom.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @GetMapping
    public Result<List<Seat>> getAllSeats(
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String type) {
        return seatService.getAllSeats(floor, area, type);
    }

    @GetMapping("/{id}")
    public Result<Seat> getSeatById(@PathVariable Long id) {
        return seatService.getSeatById(id);
    }

    @PostMapping
    public Result<Seat> createSeat(@RequestBody Seat seat) {
        return seatService.createSeat(seat);
    }

    @PutMapping("/{id}")
    public Result<Seat> updateSeat(@PathVariable Long id, @RequestBody Seat seat) {
        return seatService.updateSeat(id, seat);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteSeat(@PathVariable Long id) {
        return seatService.deleteSeat(id);
    }

    @PutMapping("/{id}/status")
    public Result<Seat> updateSeatStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        return seatService.updateSeatStatus(id, status);
    }
}
