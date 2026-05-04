package com.tourism.ticket.controller;

import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.TicketType;
import com.tourism.ticket.service.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-type")
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeService ticketTypeService;

    @GetMapping("/list/{attractionId}")
    public Result<List<TicketType>> listByAttraction(@PathVariable Long attractionId) {
        return ticketTypeService.listByAttraction(attractionId);
    }

    @GetMapping("/{id}")
    public Result<TicketType> getById(@PathVariable Long id) {
        return ticketTypeService.getById(id);
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<TicketType>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long attractionId) {
        return ticketTypeService.page(current, size, attractionId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody TicketType ticketType) {
        return ticketTypeService.create(ticketType);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@RequestBody TicketType ticketType) {
        return ticketTypeService.update(ticketType);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        return ticketTypeService.delete(id);
    }
}