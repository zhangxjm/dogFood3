package com.office.supply.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.supply.entity.PurchaseRecord;
import com.office.supply.entity.Supply;
import com.office.supply.entity.User;
import com.office.supply.service.PurchaseRecordService;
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
@RequestMapping("/purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseRecordService purchaseRecordService;
    private final SupplyService supplyService;
    private final UserService userService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       Model model) {
        Page<PurchaseRecord> result = purchaseRecordService.getPage(pageNum, pageSize);
        List<Supply> supplies = supplyService.list();
        
        model.addAttribute("purchases", result.getRecords());
        model.addAttribute("supplies", supplies);
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "purchase/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        List<Supply> supplies = supplyService.list();
        model.addAttribute("supplies", supplies);
        return "purchase/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute PurchaseRecord purchaseRecord,
                      @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        purchaseRecordService.createPurchase(purchaseRecord, user.getId());
        return "redirect:/purchase/list";
    }
}