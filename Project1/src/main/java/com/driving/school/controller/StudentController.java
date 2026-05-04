package com.driving.school.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.driving.school.entity.Coach;
import com.driving.school.entity.Student;
import com.driving.school.entity.VehicleType;
import com.driving.school.service.CoachService;
import com.driving.school.service.StudentService;
import com.driving.school.service.VehicleTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CoachService coachService;

    @Autowired
    private VehicleTypeService vehicleTypeService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer currentStage,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        Page<Student> studentPage = studentService.findByPage(page, size, keyword, currentStage, status);
        model.addAttribute("studentPage", studentPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentStage", currentStage);
        model.addAttribute("status", status);
        return "student/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        Student student = new Student();
        student.setStudentCode(studentService.generateStudentCode());
        student.setCurrentStage(1);
        student.setStatus(1);
        student.setEnrollDate(LocalDate.now());
        
        List<Coach> coaches = coachService.findAllActive();
        List<VehicleType> vehicleTypes = vehicleTypeService.findAllActive();
        
        model.addAttribute("student", student);
        model.addAttribute("coaches", coaches);
        model.addAttribute("vehicleTypes", vehicleTypes);
        return "student/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Student student = studentService.getById(id);
        List<Coach> coaches = coachService.findAllActive();
        List<VehicleType> vehicleTypes = vehicleTypeService.findAllActive();
        
        model.addAttribute("student", student);
        model.addAttribute("coaches", coaches);
        model.addAttribute("vehicleTypes", vehicleTypes);
        return "student/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Student student) {
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        if (student.getCurrentStage() == null) {
            student.setCurrentStage(1);
        }
        if (student.getEnrollDate() == null) {
            student.setEnrollDate(LocalDate.now());
        }
        studentService.saveOrUpdate(student);
        return "redirect:/student/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        studentService.removeById(id);
        return "redirect:/student/list";
    }
}
