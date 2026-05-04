package com.office.supply.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.Supply;
import com.office.supply.entity.SupplyCategory;
import com.office.supply.service.InventoryService;
import com.office.supply.service.SupplyCategoryService;
import com.office.supply.service.SupplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/supply")
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;
    private final SupplyCategoryService supplyCategoryService;
    private final InventoryService inventoryService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       Model model) {
        Page<Supply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Supply> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Supply::getCreateTime);
        Page<Supply> result = supplyService.page(page, wrapper);
        
        List<SupplyCategory> categories = supplyCategoryService.list();
        
        model.addAttribute("supplies", result.getRecords());
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", pageNum);
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("total", result.getTotal());
        
        return "supply/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        List<SupplyCategory> categories = supplyCategoryService.list();
        model.addAttribute("categories", categories);
        return "supply/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Supply supply) {
        supplyService.save(supply);
        return "redirect:/supply/list";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Supply supply = supplyService.getById(id);
        List<SupplyCategory> categories = supplyCategoryService.list();
        model.addAttribute("supply", supply);
        model.addAttribute("categories", categories);
        return "supply/edit";
    }

    @PostMapping("/edit")
    public String edit(@ModelAttribute Supply supply) {
        supplyService.updateById(supply);
        return "redirect:/supply/list";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        supplyService.removeById(id);
        return "redirect:/supply/list";
    }

    @GetMapping("/category/list")
    public String categoryList(Model model) {
        List<SupplyCategory> categories = supplyCategoryService.list();
        model.addAttribute("categories", categories);
        return "supply/category-list";
    }

    @PostMapping("/category/add")
    public String addCategory(@ModelAttribute SupplyCategory category) {
        supplyCategoryService.save(category);
        return "redirect:/supply/category/list";
    }

    @PostMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        supplyCategoryService.removeById(id);
        return "redirect:/supply/category/list";
    }
}