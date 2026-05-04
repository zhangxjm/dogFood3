package com.tourism.ticket.controller;

import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.Attraction;
import com.tourism.ticket.service.AttractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attraction")
@RequiredArgsConstructor
public class AttractionController {

    private final AttractionService attractionService;

    @GetMapping("/list")
    public Result<List<Attraction>> list() {
        return attractionService.list();
    }

    @GetMapping("/detail/{id}")
    public Result<Attraction> getById(@PathVariable Long id) {
        return attractionService.getById(id);
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<Attraction>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name) {
        return attractionService.page(current, size, name);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody Attraction attraction) {
        return attractionService.create(attraction);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@RequestBody Attraction attraction) {
        return attractionService.update(attraction);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        return attractionService.delete(id);
    }
}