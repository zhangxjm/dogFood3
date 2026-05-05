package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.Student;
import com.driving.school.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/list")
    public Result<List<Student>> list() {
        List<Student> list = studentService.listActiveStudents();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return Result.error("学员不存在");
        }
        return Result.success(student);
    }
    
    @GetMapping("/no/{studentNo}")
    public Result<Student> getByNo(@PathVariable String studentNo) {
        Student student = studentService.getByStudentNo(studentNo);
        if (student == null) {
            return Result.error("学员不存在");
        }
        return Result.success(student);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Student student) {
        try {
            boolean result = studentService.addStudent(student);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Student student) {
        try {
            boolean result = studentService.updateStudent(student);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = studentService.deleteStudent(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
