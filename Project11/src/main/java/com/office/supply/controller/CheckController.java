package com.office.supply.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.InventoryCheck;
import com.office.supply.entity.Supply;
import com.office.supply.entity.User;
import com.office.supply.service.InventoryCheckService;
import com.office.supply.service.InventoryService;
import com.office.supply.service.SupplyService;
import com.office.supply.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/check")
@RequiredArgsConstructor
public class CheckController {

    private final InventoryCheckService inventoryCheckService;
    private final SupplyService supplyService;
    private final InventoryService inventoryService;
    private final UserService userService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       Model model) {
        Page<InventoryCheck> result = inventoryCheckService.getPage(pageNum, pageSize);
        List<Supply> supplies = supplyService.list();
        
        model.addAttribute("checks", result.getRecords());
        model.addAttribute("supplies", supplies);
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "check/list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        List<Inventory> inventories = inventoryService.list();
        model.addAttribute("inventories", inventories);
        return "check/create";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute InventoryCheck inventoryCheck,
                         @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        inventoryCheckService.createCheck(inventoryCheck, user.getId());
        return "redirect:/check/list";
    }

    @PostMapping("/confirm/{id}")
    public String confirm(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        inventoryCheckService.confirmCheck(id, user.getId());
        return "redirect:/check/list";
    }
}