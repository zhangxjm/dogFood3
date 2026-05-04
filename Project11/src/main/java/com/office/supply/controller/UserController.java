package com.office.supply.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SupplyService supplyService;
    private final InventoryService inventoryService;
    private final RequisitionService requisitionService;
    private final SupplyCategoryService supplyCategoryService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        
        Page<Requisition> myRequisitions = requisitionService.getMyRequisitions(user.getId(), 1, 5);
        
        model.addAttribute("user", user);
        model.addAttribute("requisitions", myRequisitions.getRecords());
        
        return "user/dashboard";
    }
}