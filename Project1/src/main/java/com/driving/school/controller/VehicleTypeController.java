package com.driving.school.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.driving.school.entity.VehicleType;
import com.driving.school.service.VehicleTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/vehicle")
public class VehicleTypeController {

    @Autowired
    private VehicleTypeService vehicleTypeService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<VehicleType> vehiclePage = vehicleTypeService.findByPage(page, size, keyword);
        model.addAttribute("vehiclePage", vehiclePage);
        model.addAttribute("keyword", keyword);
        return "vehicle/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("vehicle", new VehicleType());
        return "vehicle/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        VehicleType vehicle = vehicleTypeService.getById(id);
        model.addAttribute("vehicle", vehicle);
        return "vehicle/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute VehicleType vehicle) {
        if (vehicle.getStatus() == null) {
            vehicle.setStatus(1);
        }
        vehicleTypeService.saveOrUpdate(vehicle);
        return "redirect:/vehicle/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        vehicleTypeService.removeById(id);
        return "redirect:/vehicle/list";
    }
}
