package com.company.bus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.bus.entity.BusApprovalRecord;
import com.company.bus.entity.BusDispatchRequest;
import com.company.bus.entity.BusUsageRecord;
import com.company.bus.entity.BusVehicle;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.BusApprovalRecordMapper;
import com.company.bus.mapper.BusDispatchRequestMapper;
import com.company.bus.mapper.BusUsageRecordMapper;
import com.company.bus.mapper.BusVehicleMapper;
import com.company.bus.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class DispatchApprovalService {
    
    @Autowired
    private BusDispatchRequestMapper dispatchRequestMapper;
    
    @Autowired
    private BusApprovalRecordMapper approvalRecordMapper;
    
    @Autowired
    private BusUsageRecordMapper usageRecordMapper;
    
    @Autowired
    private BusVehicleMapper vehicleMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Transactional
    public String submitRequest(Long requestId) {
        BusDispatchRequest request = dispatchRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new RuntimeException("只能提交待提交的申请");
        }
        
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.inSql(SysUser::getId, 
            "SELECT ur.user_id FROM sys_user_role ur " +
            "JOIN sys_role r ON ur.role_id = r.id " +
            "WHERE r.role_code = 'APPROVER' OR r.role_code = 'ADMIN'");
        queryWrapper.last("LIMIT 1");
        SysUser approver = userMapper.selectOne(queryWrapper);
        
        request.setStatus(1);
        request.setCurrentApproverId(approver != null ? approver.getId() : 1);
        dispatchRequestMapper.updateById(request);
        
        return "提交成功，等待审批";
    }
    
    @Transactional
    public String approveRequest(Long requestId, String comment) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        SysUser approver = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        BusDispatchRequest request = dispatchRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (request.getStatus() != 1) {
            throw new RuntimeException("只能审批待审批的申请");
        }
        
        request.setStatus(2);
        request.setCurrentApproverId(null);
        dispatchRequestMapper.updateById(request);
        
        BusApprovalRecord record = new BusApprovalRecord();
        record.setRequestId(requestId);
        record.setApproverId(approver.getId());
        record.setApproverName(approver.getRealName());
        record.setApprovalAction(1);
        record.setApprovalComment(comment);
        record.setApprovalTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);
        
        if (request.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(request.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus(2);
                vehicleMapper.updateById(vehicle);
            }
        }
        
        return "审批通过";
    }
    
    @Transactional
    public String rejectRequest(Long requestId, String comment, String rejectReason) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        SysUser approver = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        BusDispatchRequest request = dispatchRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (request.getStatus() != 1) {
            throw new RuntimeException("只能审批待审批的申请");
        }
        
        request.setStatus(3);
        request.setCurrentApproverId(null);
        request.setRejectReason(rejectReason);
        dispatchRequestMapper.updateById(request);
        
        BusApprovalRecord record = new BusApprovalRecord();
        record.setRequestId(requestId);
        record.setApproverId(approver.getId());
        record.setApproverName(approver.getRealName());
        record.setApprovalAction(2);
        record.setApprovalComment(comment);
        record.setApprovalTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);
        
        return "已驳回申请";
    }
    
    @Transactional
    public String cancelRequest(Long requestId) {
        BusDispatchRequest request = dispatchRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (request.getStatus() >= 4) {
            throw new RuntimeException("该申请无法取消");
        }
        
        request.setStatus(5);
        dispatchRequestMapper.updateById(request);
        
        return "已取消申请";
    }
    
    @Transactional
    public String completeRequest(Long requestId, Long startMileage, Long endMileage, String remark) {
        BusDispatchRequest request = dispatchRequestMapper.selectById(requestId);
        if (request == null) {
            throw new RuntimeException("申请不存在");
        }
        if (request.getStatus() != 2) {
            throw new RuntimeException("只能完成已审批通过的申请");
        }
        
        request.setStatus(4);
        dispatchRequestMapper.updateById(request);
        
        if (request.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(request.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus(1);
                if (endMileage != null) {
                    vehicle.setMileage(endMileage);
                }
                vehicleMapper.updateById(vehicle);
            }
        }
        
        BusUsageRecord usageRecord = new BusUsageRecord();
        usageRecord.setRequestId(requestId);
        usageRecord.setVehicleId(request.getVehicleId());
        usageRecord.setPlateNumber(request.getPlateNumber());
        usageRecord.setStartMileage(startMileage);
        usageRecord.setEndMileage(endMileage);
        usageRecord.setActualStartTime(request.getStartTime());
        usageRecord.setActualEndTime(LocalDateTime.now());
        usageRecord.setPurpose(request.getPurpose());
        usageRecord.setStartPlace(request.getStartPlace());
        usageRecord.setEndPlace(request.getEndPlace());
        usageRecord.setRemark(remark);
        usageRecordMapper.insert(usageRecord);
        
        return "使用完成";
    }
    
    public String generateRequestNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "BD" + LocalDateTime.now().format(formatter);
    }
}
