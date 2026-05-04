package com.office.supply.controller;

import com.office.supply.entity.*;
import com.office.supply.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final SupplyService supplyService;
    private final SupplyCategoryService supplyCategoryService;
    private final InventoryService inventoryService;
    private final RequisitionService requisitionService;
    private final PurchaseRecordService purchaseRecordService;
    private final InventoryCheckService inventoryCheckService;
    private final DepartmentService departmentService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        
        long supplyCount = supplyService.count();
        long requisitionCount = requisitionService.count();
        List<Inventory> lowStockList = inventoryService.getLowStockList();
        
        model.addAttribute("user", user);
        model.addAttribute("supplyCount", supplyCount);
        model.addAttribute("requisitionCount", requisitionCount);
        model.addAttribute("lowStockList", lowStockList);
        model.addAttribute("lowStockCount", lowStockList.size());
        
        return "admin/dashboard";
    }
}