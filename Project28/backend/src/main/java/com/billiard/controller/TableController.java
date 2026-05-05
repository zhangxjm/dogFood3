package com.billiard.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.Table;
import com.billiard.service.TableService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @GetMapping
    public Result<Page<Table>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String tableNo,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        Page<Table> page = tableService.pageTable(current, size, tableNo, type, status);
        return Result.success(page);
    }

    @GetMapping("/all")
    public Result<List<Table>> listAll() {
        List<Table> tables = tableService.listAllTables();
        return Result.success(tables);
    }

    @GetMapping("/available")
    public Result<List<Table>> listAvailable() {
        List<Table> tables = tableService.listAvailableTables();
        return Result.success(tables);
    }

    @GetMapping("/{id}")
    public Result<Table> getById(@PathVariable Long id) {
        Table table = tableService.getById(id);
        return Result.success(table);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Table table) {
        boolean result = tableService.createTable(table);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Table table) {
        boolean result = tableService.updateTable(table);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = tableService.deleteTable(id);
        return Result.success(result);
    }
}
