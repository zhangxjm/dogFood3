package com.driving.school.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Student;
import com.driving.school.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService extends ServiceImpl<StudentMapper, Student> {
    
    public List<Student> listActiveStudents() {
        return list(new LambdaQueryWrapper<Student>()
                .eq(Student::getStatus, 1)
                .eq(Student::getDeleted, 0)
                .orderByDesc(Student::getCreateTime));
    }
    
    public Student getByStudentNo(String studentNo) {
        return getOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, studentNo)
                .eq(Student::getDeleted, 0));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addStudent(Student student) {
        student.setStatus(1);
        if (student.getStudentNo() == null || student.getStudentNo().isEmpty()) {
            student.setStudentNo("STU" + System.currentTimeMillis());
        }
        return save(student);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStudent(Student student) {
        return updateById(student);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStudent(Long id) {
        return removeById(id);
    }
    
    public Student getStudentById(Long id) {
        return getById(id);
    }
}
