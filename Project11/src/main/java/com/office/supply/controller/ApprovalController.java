package com.office.supply.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.supply.entity.Requisition;
import com.office.supply.entity.RequisitionItem;
import com.office.supply.entity.User;
import com.office.supply.service.RequisitionService;
import com.office.supply.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/approval")
@RequiredArgsConstructor
public class ApprovalController {

    private final RequisitionService requisitionService;
    private final UserService userService;

    @GetMapping("/list")
    public String pendingList(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              Model model) {
        Page<Requisition> result = requisitionService.getPendingApprovals(pageNum, pageSize);
        
        model.addAttribute("requisitions", result.getRecords());
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "approval/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Requisition requisition = requisitionService.getById(id);
        List<RequisitionItem> items = requisitionService.getItemsByRequisitionId(id);
        
        model.addAttribute("requisition", requisition);
        model.addAttribute("items", items);
        
        return "approval/detail";
    }

    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id,
                          @RequestParam Boolean approved,
                          @RequestParam(required = false) String remark,
                          @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        requisitionService.approve(id, approved, remark, user.getId());
        return "redirect:/approval/list";
    }
}