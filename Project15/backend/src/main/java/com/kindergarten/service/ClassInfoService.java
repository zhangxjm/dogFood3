package com.kindergarten.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kindergarten.entity.ClassInfo;
import com.kindergarten.mapper.ClassInfoMapper;
import org.springframework.stereotype.Service;

@Service
public class ClassInfoService extends ServiceImpl<ClassInfoMapper, ClassInfo> {

    public Page<ClassInfo> pageList(Integer pageNum, Integer pageSize, String className) {
        Page<ClassInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        if (className != null && !className.isEmpty()) {
            wrapper.like(ClassInfo::getClassName, className);
        }
        wrapper.eq(ClassInfo::getDeleted, 0)
                .orderByDesc(ClassInfo::getCreateTime);
        return this.page(page, wrapper);
    }

    public boolean createClass(ClassInfo classInfo) {
        classInfo.setStatus(1);
        classInfo.setDeleted(0);
        classInfo.setStudentCount(0);
        return this.save(classInfo);
    }

    public boolean updateClass(ClassInfo classInfo) {
        return this.updateById(classInfo);
    }

    public boolean deleteClass(Long id) {
        ClassInfo classInfo = new ClassInfo();
        classInfo.setId(id);
        classInfo.setDeleted(1);
        return this.updateById(classInfo);
    }
}