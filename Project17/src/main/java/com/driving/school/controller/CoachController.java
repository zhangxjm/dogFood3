package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.Coach;
import com.driving.school.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coach")
public class CoachController {
    
    @Autowired
    private CoachService coachService;
    
    @GetMapping("/list")
    public Result<List<Coach>> list() {
        List<Coach> list = coachService.listActiveCoaches();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Coach> getById(@PathVariable Long id) {
        Coach coach = coachService.getCoachById(id);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        return Result.success(coach);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Coach coach) {
        try {
            boolean result = coachService.addCoach(coach);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Coach coach) {
        try {
            boolean result = coachService.updateCoach(coach);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = coachService.deleteCoach(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
