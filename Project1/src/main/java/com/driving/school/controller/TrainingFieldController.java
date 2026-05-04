package com.driving.school.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.driving.school.entity.TrainingField;
import com.driving.school.service.TrainingFieldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/field")
public class TrainingFieldController {

    @Autowired
    private TrainingFieldService trainingFieldService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<TrainingField> fieldPage = trainingFieldService.findByPage(page, size, keyword);
        model.addAttribute("fieldPage", fieldPage);
        model.addAttribute("keyword", keyword);
        return "field/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("field", new TrainingField());
        return "field/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        TrainingField field = trainingFieldService.getById(id);
        model.addAttribute("field", field);
        return "field/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute TrainingField field) {
        if (field.getStatus() == null) {
            field.setStatus(1);
        }
        trainingFieldService.saveOrUpdate(field);
        return "redirect:/field/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        trainingFieldService.removeById(id);
        return "redirect:/field/list";
    }
}
