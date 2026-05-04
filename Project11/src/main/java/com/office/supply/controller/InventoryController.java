package com.office.supply.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.Supply;
import com.office.supply.service.InventoryService;
import com.office.supply.service.SupplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final SupplyService supplyService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       Model model) {
        Page<Inventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Inventory::getCreateTime);
        Page<Inventory> result = inventoryService.page(page, wrapper);
        
        List<Supply> supplies = supplyService.list();
        
        model.addAttribute("inventories", result.getRecords());
        model.addAttribute("supplies", supplies);
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "inventory/list";
    }

    @GetMapping("/low-stock")
    public String lowStock(Model model) {
        List<Inventory> lowStockList = inventoryService.getLowStockList();
        model.addAttribute("lowStockList", lowStockList);
        return "inventory/low-stock";
    }

    @PostMapping("/stock-in")
    public String stockIn(@RequestParam Long supplyId,
                          @RequestParam Integer quantity,
                          @RequestParam java.math.BigDecimal unitPrice) {
        inventoryService.addStock(supplyId, quantity, unitPrice);
        return "redirect:/inventory/list";
    }
}