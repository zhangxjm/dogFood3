package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.Payment;
import com.music.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/list")
    public Result<List<Payment>> list(@RequestParam(required = false) Long studentId) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(Payment::getStudentId, studentId);
        }
        wrapper.orderByDesc(Payment::getCreateTime);
        List<Payment> list = paymentService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Payment>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String status) {
        Page<Payment> page = new Page<>(current, size);
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(Payment::getStudentId, studentId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Payment::getStatus, status);
        }
        wrapper.orderByDesc(Payment::getCreateTime);
        Page<Payment> result = paymentService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Payment> getById(@PathVariable Long id) {
        Payment payment = paymentService.getById(id);
        return Result.success(payment);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Payment payment) {
        boolean save = paymentService.save(payment);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Payment payment) {
        boolean update = paymentService.updateById(payment);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = paymentService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
