package com.carmaint.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.*;
import com.carmaint.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "维修工单管理")
@RestController
@RequestMapping("/api/repairOrder")
@RequiredArgsConstructor
public class RepairOrderController {

    private final RepairOrderService repairOrderService;
    private final OrderRepairItemService orderRepairItemService;
    private final OrderPartsService orderPartsService;
    private final VehicleService vehicleService;
    private final CarOwnerService carOwnerService;
    private final EmployeeService employeeService;
    private final RepairRecordService repairRecordService;
    private final PartsService partsService;

    @Operation(summary = "分页查询工单")
    @GetMapping("/page")
    public Result<List<RepairOrder>> page(PageQuery pageQuery,
                                            @RequestParam(required = false) String orderNo,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String orderType) {
        Page<RepairOrder> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(orderNo), RepairOrder::getOrderNo, orderNo)
                .eq(StringUtils.hasText(status), RepairOrder::getStatus, status)
                .eq(StringUtils.hasText(orderType), RepairOrder::getOrderType, orderType)
                .orderByDesc(RepairOrder::getCreateTime);
        Page<RepairOrder> result = repairOrderService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "根据ID查询工单详情")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> getById(@PathVariable Long id) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.success(null);
        }
        
        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrder(order);
        
        Vehicle vehicle = vehicleService.getById(order.getVehicleId());
        vo.setVehicle(vehicle);
        
        CarOwner owner = carOwnerService.getById(order.getOwnerId());
        vo.setOwner(owner);
        
        if (order.getAssignEmpId() != null) {
            Employee emp = employeeService.getById(order.getAssignEmpId());
            if (emp != null) {
                emp.setPassword(null);
                vo.setAssignEmp(emp);
            }
        }
        
        List<OrderRepairItem> items = orderRepairItemService.list(
                new LambdaQueryWrapper<OrderRepairItem>().eq(OrderRepairItem::getOrderId, id)
        );
        vo.setRepairItems(items);
        
        List<OrderParts> parts = orderPartsService.list(
                new LambdaQueryWrapper<OrderParts>().eq(OrderParts::getOrderId, id)
        );
        vo.setParts(parts);
        
        return Result.success(vo);
    }

    @Operation(summary = "创建工单(到店登记)")
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> create(@RequestBody CreateOrderDTO dto) {
        RepairOrder order = new RepairOrder();
        order.setOrderNo("WO" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss"));
        order.setVehicleId(dto.getVehicleId());
        order.setOwnerId(dto.getOwnerId());
        order.setArriveTime(LocalDateTime.now());
        order.setOrderType(dto.getOrderType());
        order.setStatus("PENDING");
        order.setMileage(dto.getMileage());
        order.setFuelLevel(dto.getFuelLevel());
        order.setFaultDescription(dto.getFaultDescription());
        order.setCustomerRequest(dto.getCustomerRequest());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setActualAmount(BigDecimal.ZERO);
        
        repairOrderService.save(order);
        
        if (dto.getRepairItems() != null) {
            for (OrderRepairItem item : dto.getRepairItems()) {
                item.setOrderId(order.getId());
                item.setStatus("PENDING");
                orderRepairItemService.save(item);
            }
        }
        
        if (dto.getParts() != null) {
            for (OrderParts part : dto.getParts()) {
                part.setOrderId(order.getId());
                part.setStatus("PENDING");
                orderPartsService.save(part);
            }
        }
        
        return Result.success(order.getId());
    }

    @Operation(summary = "派工")
    @PostMapping("/assign/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> assign(@PathVariable Long id, @RequestBody AssignDTO dto) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        
        order.setAssignEmpId(dto.getEmpId());
        order.setAssignTime(LocalDateTime.now());
        order.setStatus("ASSIGNED");
        repairOrderService.updateById(order);
        
        return Result.success();
    }

    @Operation(summary = "开始维修")
    @PostMapping("/start/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> start(@PathVariable Long id) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        
        order.setStatus("IN_PROGRESS");
        repairOrderService.updateById(order);
        
        return Result.success();
    }

    @Operation(summary = "完工")
    @PostMapping("/complete/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> complete(@PathVariable Long id, @RequestBody CompleteDTO dto) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        
        List<OrderRepairItem> items = orderRepairItemService.list(
                new LambdaQueryWrapper<OrderRepairItem>().eq(OrderRepairItem::getOrderId, id)
        );
        List<OrderParts> parts = orderPartsService.list(
                new LambdaQueryWrapper<OrderParts>().eq(OrderParts::getOrderId, id)
        );
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderRepairItem item : items) {
            totalAmount = totalAmount.add(item.getTotalPrice() != null ? item.getTotalPrice() : BigDecimal.ZERO);
            if (item.getWorkHourFee() != null) {
                totalAmount = totalAmount.add(item.getWorkHourFee());
            }
        }
        for (OrderParts part : parts) {
            totalAmount = totalAmount.add(part.getTotalPrice() != null ? part.getTotalPrice() : BigDecimal.ZERO);
        }
        
        order.setStatus("COMPLETED");
        order.setCompleteTime(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setRemark(dto.getRemark());
        repairOrderService.updateById(order);
        
        return Result.success();
    }

    @Operation(summary = "结算")
    @PostMapping("/settle/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> settle(@PathVariable Long id, @RequestBody SettleDTO dto) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        
        order.setStatus("SETTLED");
        order.setSettleTime(LocalDateTime.now());
        order.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        order.setActualAmount(dto.getActualAmount());
        order.setPaymentMethod(dto.getPaymentMethod());
        repairOrderService.updateById(order);
        
        List<OrderParts> parts = orderPartsService.list(
                new LambdaQueryWrapper<OrderParts>().eq(OrderParts::getOrderId, id)
        );
        for (OrderParts part : parts) {
            if (part.getPartsId() != null && part.getQuantity() != null) {
                Parts p = partsService.getById(part.getPartsId());
                if (p != null) {
                    p.setStockQuantity(p.getStockQuantity() - part.getQuantity());
                    partsService.updateById(p);
                }
            }
        }
        
        Vehicle vehicle = vehicleService.getById(order.getVehicleId());
        if (vehicle != null) {
            vehicle.setMileage(order.getMileage());
            vehicle.setLastMaintainDate(LocalDateTime.now().toLocalDate());
            vehicleService.updateById(vehicle);
        }
        
        RepairRecord record = new RepairRecord();
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setVehicleId(order.getVehicleId());
        if (vehicle != null) {
            record.setPlateNumber(vehicle.getPlateNumber());
        }
        CarOwner owner = carOwnerService.getById(order.getOwnerId());
        if (owner != null) {
            record.setOwnerName(owner.getOwnerName());
        }
        record.setOrderType(order.getOrderType());
        record.setRepairDate(LocalDateTime.now().toLocalDate());
        record.setMileage(order.getMileage());
        record.setTotalAmount(order.getTotalAmount());
        record.setActualAmount(order.getActualAmount());
        record.setRemark(order.getRemark());
        repairRecordService.save(record);
        
        return Result.success();
    }

    @Operation(summary = "取消工单")
    @PostMapping("/cancel/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> cancel(@PathVariable Long id) {
        RepairOrder order = repairOrderService.getById(id);
        if (order == null) {
            return Result.error("工单不存在");
        }
        
        order.setStatus("CANCELLED");
        repairOrderService.updateById(order);
        
        return Result.success();
    }

    @Operation(summary = "更新工单明细")
    @PutMapping("/detail/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateDetail(@PathVariable Long id, @RequestBody CreateOrderDTO dto) {
        orderRepairItemService.remove(
                new LambdaQueryWrapper<OrderRepairItem>().eq(OrderRepairItem::getOrderId, id)
        );
        orderPartsService.remove(
                new LambdaQueryWrapper<OrderParts>().eq(OrderParts::getOrderId, id)
        );
        
        if (dto.getRepairItems() != null) {
            for (OrderRepairItem item : dto.getRepairItems()) {
                item.setOrderId(id);
                item.setStatus("PENDING");
                orderRepairItemService.save(item);
            }
        }
        
        if (dto.getParts() != null) {
            for (OrderParts part : dto.getParts()) {
                part.setOrderId(id);
                part.setStatus("PENDING");
                orderPartsService.save(part);
            }
        }
        
        return Result.success();
    }

    @Data
    public static class OrderDetailVO {
        private RepairOrder order;
        private Vehicle vehicle;
        private CarOwner owner;
        private Employee assignEmp;
        private List<OrderRepairItem> repairItems;
        private List<OrderParts> parts;
    }

    @Data
    public static class CreateOrderDTO {
        private Long vehicleId;
        private Long ownerId;
        private String orderType;
        private Integer mileage;
        private String fuelLevel;
        private String faultDescription;
        private String customerRequest;
        private List<OrderRepairItem> repairItems;
        private List<OrderParts> parts;
    }

    @Data
    public static class AssignDTO {
        private Long empId;
    }

    @Data
    public static class CompleteDTO {
        private String remark;
    }

    @Data
    public static class SettleDTO {
        private BigDecimal discountAmount;
        private BigDecimal actualAmount;
        private String paymentMethod;
    }
}
