package com.office.supply.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.office.supply.entity.*;
import com.office.supply.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final RequisitionService requisitionService;
    private final InventoryService inventoryService;
    private final PurchaseRecordService purchaseRecordService;
    private final DepartmentService departmentService;
    private final SupplyService supplyService;
    private final SupplyCategoryService supplyCategoryService;

    @GetMapping("/overview")
    public String overview(Model model) {
        long totalSupplies = supplyService.count();
        long totalRequisitions = requisitionService.count();
        List<Inventory> lowStockList = inventoryService.getLowStockList();
        
        List<Department> departments = departmentService.list();
        List<SupplyCategory> categories = supplyCategoryService.list();
        
        model.addAttribute("totalSupplies", totalSupplies);
        model.addAttribute("totalRequisitions", totalRequisitions);
        model.addAttribute("lowStockCount", lowStockList.size());
        model.addAttribute("departments", departments);
        model.addAttribute("categories", categories);
        
        return "statistics/overview";
    }

    @GetMapping("/department")
    public String departmentStatistics(@RequestParam(required = false) Long deptId,
                                        @RequestParam(required = false) String startDate,
                                        @RequestParam(required = false) String endDate,
                                        Model model) {
        List<Department> departments = departmentService.list();
        model.addAttribute("departments", departments);
        
        if (deptId != null) {
            LambdaQueryWrapper<Requisition> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Requisition::getDeptId, deptId);
            
            if (startDate != null && !startDate.isEmpty()) {
                LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
                wrapper.ge(Requisition::getCreateTime, start);
            }
            
            if (endDate != null && !endDate.isEmpty()) {
                LocalDateTime end = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
                wrapper.lt(Requisition::getCreateTime, end);
            }
            
            List<Requisition> requisitions = requisitionService.list(wrapper);
            model.addAttribute("requisitions", requisitions);
            model.addAttribute("selectedDeptId", deptId);
        }
        
        return "statistics/department";
    }

    @GetMapping("/history")
    public String history(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          Model model) {
        LambdaQueryWrapper<Requisition> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Requisition::getCreateTime);
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Requisition> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Requisition> result = 
            requisitionService.page(page, wrapper);
        
        model.addAttribute("requisitions", result.getRecords());
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "statistics/history";
    }
}