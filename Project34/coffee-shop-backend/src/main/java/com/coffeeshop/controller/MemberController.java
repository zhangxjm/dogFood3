package com.coffeeshop.controller;

import com.coffeeshop.config.Result;
import com.coffeeshop.entity.Member;
import com.coffeeshop.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @GetMapping("/list")
    public Result<List<Member>> list() {
        List<Member> members = memberService.getAllActive();
        return Result.success(members);
    }

    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        Member member = memberService.getById(id);
        return Result.success(member);
    }

    @GetMapping("/phone/{phone}")
    public Result<Member> getByPhone(@PathVariable String phone) {
        Member member = memberService.getByPhone(phone);
        return Result.success(member);
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody Member member) {
        boolean result = memberService.saveMember(member);
        return result ? Result.success(true) : Result.error("保存失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = memberService.deleteMember(id);
        return result ? Result.success(true) : Result.error("删除失败");
    }

    @PostMapping("/recharge/{memberId}")
    public Result<Boolean> recharge(
            @PathVariable Long memberId,
            @RequestParam BigDecimal amount) {
        boolean result = memberService.recharge(memberId, amount);
        return result ? Result.success(true) : Result.error("充值失败");
    }

    @PostMapping("/points/add/{memberId}")
    public Result<Boolean> addPoints(
            @PathVariable Long memberId,
            @RequestParam BigDecimal points) {
        boolean result = memberService.addPoints(memberId, points);
        return result ? Result.success(true) : Result.error("添加积分失败");
    }

    @PostMapping("/points/deduct/{memberId}")
    public Result<Boolean> deductPoints(
            @PathVariable Long memberId,
            @RequestParam BigDecimal points) {
        boolean result = memberService.deductPoints(memberId, points);
        return result ? Result.success(true) : Result.error("扣减积分失败");
    }
}