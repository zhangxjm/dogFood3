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
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/requisition")
@RequiredArgsConstructor
public class RequisitionController {

    private final RequisitionService requisitionService;
    private final SupplyService supplyService;
    private final UserService userService;
    private final InventoryService inventoryService;

    @GetMapping("/my-list")
    public String myList(@RequestParam(defaultValue = "1") Integer pageNum,
                         @RequestParam(defaultValue = "10") Integer pageSize,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model) {
        User user = userService.getByUsername(userDetails.getUsername());
        Page<Requisition> result = requisitionService.getMyRequisitions(user.getId(), pageNum, pageSize);
        
        model.addAttribute("requisitions", result.getRecords());
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "requisition/my-list";
    }

    @GetMapping("/create")
    public String createPage(Model model) {
        List<Supply> supplies = supplyService.list();
        model.addAttribute("supplies", supplies);
        return "requisition/create";
    }

    @PostMapping("/create")
    public String create(@RequestParam(required = false) List<Long> supplyIds,
                        @RequestParam(required = false) List<Integer> quantities,
                        @RequestParam(required = false) String remark,
                        @AuthenticationPrincipal UserDetails userDetails) {
        if (supplyIds == null || quantities == null || supplyIds.isEmpty()) {
            return "redirect:/requisition/create?error=empty";
        }
        
        User user = userService.getByUsername(userDetails.getUsername());
        
        Requisition requisition = new Requisition();
        requisition.setUserId(user.getId());
        requisition.setDeptId(user.getDeptId());
        requisition.setRemark(remark);
        
        List<RequisitionItem> items = new ArrayList<>();
        for (int i = 0; i < supplyIds.size(); i++) {
            if (quantities.get(i) != null && quantities.get(i) > 0) {
                RequisitionItem item = new RequisitionItem();
                item.setSupplyId(supplyIds.get(i));
                item.setQuantity(quantities.get(i));
                items.add(item);
            }
        }
        
        if (items.isEmpty()) {
            return "redirect:/requisition/create?error=empty";
        }
        
        requisitionService.createRequisition(requisition, items);
        
        return "redirect:/requisition/my-list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Requisition requisition = requisitionService.getById(id);
        List<RequisitionItem> items = requisitionService.getItemsByRequisitionId(id);
        
        model.addAttribute("requisition", requisition);
        model.addAttribute("items", items);
        
        return "requisition/detail";
    }

    @PostMapping("/receive/{id}")
    public String receive(@PathVariable Long id) {
        requisitionService.receive(id);
        return "redirect:/requisition/my-list";
    }
}