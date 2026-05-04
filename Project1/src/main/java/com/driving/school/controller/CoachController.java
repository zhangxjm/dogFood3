package com.driving.school.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.driving.school.entity.Coach;
import com.driving.school.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/coach")
public class CoachController {

    @Autowired
    private CoachService coachService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<Coach> coachPage = coachService.findByPage(page, size, keyword);
        model.addAttribute("coachPage", coachPage);
        model.addAttribute("keyword", keyword);
        return "coach/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("coach", new Coach());
        return "coach/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Coach coach = coachService.getById(id);
        model.addAttribute("coach", coach);
        return "coach/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Coach coach) {
        if (coach.getStatus() == null) {
            coach.setStatus(1);
        }
        coachService.saveOrUpdate(coach);
        return "redirect:/coach/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        coachService.removeById(id);
        return "redirect:/coach/list";
    }
}
