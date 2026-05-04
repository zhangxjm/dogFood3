package com.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.PageQuery;
import com.community.common.PageResult;
import com.community.common.Result;
import com.community.dto.AssignDTO;
import com.community.dto.CompleteDTO;
import com.community.entity.RepairRequest;
import com.community.entity.User;
import com.community.mapper.UserMapper;
import com.community.service.RepairRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/repair")
@RequiredArgsConstructor
public class RepairRequestController {

    private final RepairRequestService repairRequestService;
    private final UserMapper userMapper;

    @GetMapping("/page")
    public Result<PageResult<RepairRequest>> getPage(PageQuery query,
            @RequestParam(required = false) String repairType,
            @RequestParam(required = false) String status) {
        return Result.success(repairRequestService.getPage(query, repairType, status, null));
    }

    @GetMapping("/my")
    public Result<PageResult<RepairRequest>> getMyPage(PageQuery query, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(repairRequestService.getPage(query, null, null, user.getId()));
    }

    @GetMapping("/{id}")
    public Result<RepairRequest> getById(@PathVariable Long id) {
        return Result.success(repairRequestService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody RepairRequest request, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        request.setUserId(user.getId());
        request.setUserName(user.getRealName());
        request.setPhone(user.getPhone());
        boolean success = repairRequestService.create(request);
        return success ? Result.success() : Result.error("提交失败");
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody RepairRequest request) {
        request.setId(id);
        boolean success = repairRequestService.update(request);
        return success ? Result.success() : Result.error("更新失败");
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> assign(@PathVariable Long id, @RequestBody AssignDTO dto) {
        boolean success = repairRequestService.assign(id, dto.getHandlerId(), 
                dto.getHandlerName(), dto.getHandlerPhone());
        return success ? Result.success() : Result.error("派单失败");
    }

    @PutMapping("/{id}/process")
    public Result<Void> process(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.error("用户不存在");
        }
        boolean success = repairRequestService.process(id, user.getId());
        return success ? Result.success() : Result.error("开始处理失败");
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody CompleteDTO dto) {
        boolean success = repairRequestService.complete(id, dto.getHandleDescription(),
                dto.getHandleImages(), dto.getCost(), dto.getRating(), dto.getComment());
        return success ? Result.success() : Result.error("完成处理失败");
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> close(@PathVariable Long id) {
        boolean success = repairRequestService.close(id);
        return success ? Result.success() : Result.error("关闭失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = repairRequestService.deleteById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
