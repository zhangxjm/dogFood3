package com.driving.school.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/coach")
    public String coachPage() {
        return "coach/list";
    }
    
    @GetMapping("/vehicle")
    public String vehiclePage() {
        return "vehicle/list";
    }
    
    @GetMapping("/timeslot")
    public String timeSlotPage() {
        return "timeslot/list";
    }
    
    @GetMapping("/schedule")
    public String schedulePage() {
        return "schedule/list";
    }
    
    @GetMapping("/student")
    public String studentPage() {
        return "student/list";
    }
    
    @GetMapping("/appointment")
    public String appointmentPage() {
        return "appointment/list";
    }
    
    @GetMapping("/maintenance")
    public String maintenancePage() {
        return "maintenance/list";
    }
    
    @GetMapping("/booking")
    public String bookingPage() {
        return "booking/index";
    }
}
