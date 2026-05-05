package com.express.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.express.entity.ExpressPackage;
import com.express.entity.PickupRecord;
import com.express.mapper.ExpressPackageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpressPackageService extends ServiceImpl<ExpressPackageMapper, ExpressPackage> {
    
    private final PickupCodeService pickupCodeService;
    private final PickupRecordService pickupRecordService;
    
    @Value("${express.expire-days:7}")
    private Integer expireDays;
    
    public boolean existsByPickupCode(String pickupCode) {
        return this.lambdaQuery()
                .eq(ExpressPackage::getPickupCode, pickupCode)
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
                .exists();
    }
    
    public ExpressPackage findByPickupCode(String pickupCode) {
        return this.lambdaQuery()
                .eq(ExpressPackage::getPickupCode, pickupCode)
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
                .one();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public ExpressPackage inStorage(ExpressPackage expressPackage) {
        String pickupCode = pickupCodeService.generatePickupCode();
        expressPackage.setPickupCode(pickupCode);
        expressPackage.setStatus(ExpressPackage.STATUS_IN_STORAGE);
        expressPackage.setInTime(LocalDateTime.now());
        expressPackage.setExpireTime(LocalDateTime.now().plusDays(expireDays));
        this.save(expressPackage);
        return expressPackage;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public PickupRecord pickup(String pickupCode, String pickupPersonName, 
                                 String pickupPersonPhone, String idCardNumber) {
        ExpressPackage pkg = this.findByPickupCode(pickupCode);
        if (pkg == null) {
            throw new RuntimeException("取件码无效或快递已被取走");
        }
        
        pkg.setStatus(ExpressPackage.STATUS_PICKED);
        pkg.setOutTime(LocalDateTime.now());
        this.updateById(pkg);
        
        PickupRecord record = new PickupRecord();
        record.setPackageId(pkg.getId());
        record.setTrackingNumber(pkg.getTrackingNumber());
        record.setPickupCode(pickupCode);
        record.setReceiverName(pkg.getReceiverName());
        record.setReceiverPhone(pkg.getReceiverPhone());
        record.setPickupPersonName(pickupPersonName);
        record.setPickupPersonPhone(pickupPersonPhone);
        record.setIdCardNumber(idCardNumber);
        record.setPickupTime(LocalDateTime.now());
        pickupRecordService.save(record);
        
        return record;
    }
    
    public Page<ExpressPackage> pageQuery(Integer pageNum, Integer pageSize, 
                                           Integer status, String keyword) {
        Page<ExpressPackage> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(ExpressPackage::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(ExpressPackage::getTrackingNumber, keyword)
                    .or().like(ExpressPackage::getPickupCode, keyword)
                    .or().like(ExpressPackage::getReceiverName, keyword)
                    .or().like(ExpressPackage::getReceiverPhone, keyword)
            );
        }
        wrapper.orderByDesc(ExpressPackage::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    public List<ExpressPackage> getRetentionPackages(Integer warningDays) {
        LocalDateTime warningTime = LocalDateTime.now().minusDays(warningDays);
        return this.lambdaQuery()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
                .le(ExpressPackage::getInTime, warningTime)
                .list();
    }
    
    public List<ExpressPackage> getExpiredPackages() {
        return this.lambdaQuery()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
                .le(ExpressPackage::getExpireTime, LocalDateTime.now())
                .list();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void markAsExpired(Long id) {
        ExpressPackage pkg = this.getById(id);
        if (pkg != null && pkg.getStatus() == ExpressPackage.STATUS_IN_STORAGE) {
            pkg.setStatus(ExpressPackage.STATUS_EXPIRED);
            this.updateById(pkg);
        }
    }
}
