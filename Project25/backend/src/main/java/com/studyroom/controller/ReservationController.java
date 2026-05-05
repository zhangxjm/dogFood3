package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.dto.ReservationRequest;
import com.studyroom.entity.Reservation;
import com.studyroom.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public Result<List<Reservation>> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/my")
    public Result<List<Reservation>> getUserReservations(
            @AuthenticationPrincipal String username) {
        return reservationService.getUserReservations(username);
    }

    @GetMapping("/{id}")
    public Result<Reservation> getReservationById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    @PostMapping
    public Result<Reservation> createReservation(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody ReservationRequest request) {
        return reservationService.createReservation(username, request);
    }

    @PutMapping("/{id}/cancel")
    public Result<Reservation> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal String username) {
        return reservationService.cancelReservation(id, username);
    }

    @PutMapping("/{id}/approve")
    public Result<Reservation> approveReservation(@PathVariable Long id) {
        return reservationService.approveReservation(id);
    }

    @PutMapping("/{id}/reject")
    public Result<Reservation> rejectReservation(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return reservationService.rejectReservation(id, reason);
    }
}
