package com.calligraphy.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.calligraphy.training.common.Result;
import com.calligraphy.training.entity.Student;
import com.calligraphy.training.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/list")
    public Result<Page<Student>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<Student> result = studentService.pageList(page, size, name, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        return Result.success(student);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Student student) {
        boolean result = studentService.save(student);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Student student) {
        boolean result = studentService.updateById(student);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = studentService.removeById(id);
        return Result.success(result);
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = studentService.removeByIds(ids);
        return Result.success(result);
    }
}