package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.BusApprovalRecord;
import com.company.bus.entity.BusDispatchRequest;
import com.company.bus.entity.BusVehicle;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.BusApprovalRecordMapper;
import com.company.bus.mapper.BusDispatchRequestMapper;
import com.company.bus.mapper.BusVehicleMapper;
import com.company.bus.mapper.SysUserMapper;
import com.company.bus.service.DispatchApprovalService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchRequestController {
    
    @Autowired
    private BusDispatchRequestMapper dispatchRequestMapper;
    
    @Autowired
    private BusApprovalRecordMapper approvalRecordMapper;
    
    @Autowired
    private DispatchApprovalService approvalService;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private BusVehicleMapper vehicleMapper;
    
    @GetMapping("/my")
    public Result<Page<BusDispatchRequest>> getMyRequests(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        Page<BusDispatchRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusDispatchRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusDispatchRequest::getApplicantId, user.getId());
        if (status != null) {
            wrapper.eq(BusDispatchRequest::getStatus, status);
        }
        wrapper.orderByDesc(BusDispatchRequest::getCreateTime);
        
        Page<BusDispatchRequest> result = dispatchRequestMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/approve")
    public Result<Page<BusDispatchRequest>> getPendingApprovals(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        Page<BusDispatchRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusDispatchRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusDispatchRequest::getStatus, 1);
        wrapper.eq(BusDispatchRequest::getCurrentApproverId, user.getId());
        wrapper.orderByDesc(BusDispatchRequest::getCreateTime);
        
        Page<BusDispatchRequest> result = dispatchRequestMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/all")
    public Result<Page<BusDispatchRequest>> getAllRequests(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String applicantName) {
        
        Page<BusDispatchRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusDispatchRequest> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(BusDispatchRequest::getStatus, status);
        }
        if (StringUtils.hasText(applicantName)) {
            wrapper.like(BusDispatchRequest::getApplicantName, applicantName);
        }
        wrapper.orderByDesc(BusDispatchRequest::getCreateTime);
        
        Page<BusDispatchRequest> result = dispatchRequestMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<BusDispatchRequest> getById(@PathVariable Long id) {
        BusDispatchRequest request = dispatchRequestMapper.selectById(id);
        if (request != null) {
            List<BusApprovalRecord> records = approvalRecordMapper.selectList(
                new LambdaQueryWrapper<BusApprovalRecord>()
                    .eq(BusApprovalRecord::getRequestId, id)
                    .orderByAsc(BusApprovalRecord::getApprovalTime)
            );
            request.setApprovalRecords(records);
        }
        return Result.success(request);
    }
    
    @PostMapping
    @OperationLog(module = "调度管理", operation = "创建申请")
    public Result<Long> create(@RequestBody BusDispatchRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        request.setApplicantId(user.getId());
        request.setApplicantName(user.getRealName());
        request.setDepartment(user.getDepartment());
        request.setRequestNo(approvalService.generateRequestNo());
        request.setStatus(0);
        
        if (request.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(request.getVehicleId());
            if (vehicle != null) {
                request.setPlateNumber(vehicle.getPlateNumber());
            }
        }
        
        dispatchRequestMapper.insert(request);
        return Result.success(request.getId());
    }
    
    @PutMapping
    @OperationLog(module = "调度管理", operation = "更新申请")
    public Result<String> update(@RequestBody BusDispatchRequest request) {
        BusDispatchRequest existing = dispatchRequestMapper.selectById(request.getId());
        if (existing == null) {
            return Result.error("申请不存在");
        }
        if (existing.getStatus() != 0) {
            return Result.error("只能编辑待提交的申请");
        }
        
        if (request.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(request.getVehicleId());
            if (vehicle != null) {
                request.setPlateNumber(vehicle.getPlateNumber());
            }
        }
        
        dispatchRequestMapper.updateById(request);
        return Result.success("更新成功");
    }
    
    @PostMapping("/submit/{id}")
    @OperationLog(module = "调度管理", operation = "提交申请")
    public Result<String> submit(@PathVariable Long id) {
        String result = approvalService.submitRequest(id);
        return Result.success(result);
    }
    
    @PostMapping("/approve/{id}")
    @OperationLog(module = "调度管理", operation = "审批通过")
    public Result<String> approve(@PathVariable Long id, @RequestBody(required = false) ApprovalRequest req) {
        String comment = req != null ? req.getComment() : "";
        String result = approvalService.approveRequest(id, comment);
        return Result.success(result);
    }
    
    @PostMapping("/reject/{id}")
    @OperationLog(module = "调度管理", operation = "审批驳回")
    public Result<String> reject(@PathVariable Long id, @RequestBody ApprovalRequest req) {
        String result = approvalService.rejectRequest(id, req.getComment(), req.getRejectReason());
        return Result.success(result);
    }
    
    @PostMapping("/cancel/{id}")
    @OperationLog(module = "调度管理", operation = "取消申请")
    public Result<String> cancel(@PathVariable Long id) {
        String result = approvalService.cancelRequest(id);
        return Result.success(result);
    }
    
    @PostMapping("/complete/{id}")
    @OperationLog(module = "调度管理", operation = "完成使用")
    public Result<String> complete(@PathVariable Long id, @RequestBody CompleteRequest req) {
        String result = approvalService.completeRequest(
            id, 
            req.getStartMileage(), 
            req.getEndMileage(), 
            req.getRemark()
        );
        return Result.success(result);
    }
    
    @Data
    public static class ApprovalRequest {
        private String comment;
        private String rejectReason;
    }
    
    @Data
    public static class CompleteRequest {
        private Long startMileage;
        private Long endMileage;
        private String remark;
    }
}
