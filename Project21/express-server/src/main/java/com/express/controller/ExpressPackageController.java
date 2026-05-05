package com.express.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.express.common.Result;
import com.express.entity.ExpressPackage;
import com.express.entity.PickupRecord;
import com.express.service.ExpressPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/package")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ExpressPackageController {
    
    private final ExpressPackageService expressPackageService;
    
    @PostMapping("/in-storage")
    public Result<ExpressPackage> inStorage(@RequestBody ExpressPackage expressPackage) {
        ExpressPackage saved = expressPackageService.inStorage(expressPackage);
        return Result.success(saved);
    }
    
    @PostMapping("/pickup")
    public Result<PickupRecord> pickup(@RequestParam String pickupCode,
                                        @RequestParam(required = false) String pickupPersonName,
                                        @RequestParam(required = false) String pickupPersonPhone,
                                        @RequestParam(required = false) String idCardNumber) {
        PickupRecord record = expressPackageService.pickup(pickupCode, pickupPersonName, 
                pickupPersonPhone, idCardNumber);
        return Result.success(record);
    }
    
    @GetMapping("/{id}")
    public Result<ExpressPackage> getById(@PathVariable Long id) {
        ExpressPackage pkg = expressPackageService.getById(id);
        return Result.success(pkg);
    }
    
    @GetMapping("/code/{pickupCode}")
    public Result<ExpressPackage> getByPickupCode(@PathVariable String pickupCode) {
        ExpressPackage pkg = expressPackageService.findByPickupCode(pickupCode);
        return Result.success(pkg);
    }
    
    @GetMapping("/page")
    public Result<Page<ExpressPackage>> pageQuery(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<ExpressPackage> page = expressPackageService.pageQuery(pageNum, pageSize, status, keyword);
        return Result.success(page);
    }
    
    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody ExpressPackage expressPackage) {
        expressPackage.setId(id);
        boolean updated = expressPackageService.updateById(expressPackage);
        return Result.success(updated);
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = expressPackageService.removeById(id);
        return Result.success(deleted);
    }
    
    @GetMapping("/retention")
    public Result<List<ExpressPackage>> getRetentionPackages(@RequestParam(defaultValue = "3") Integer warningDays) {
        List<ExpressPackage> list = expressPackageService.getRetentionPackages(warningDays);
        return Result.success(list);
    }
    
    @GetMapping("/expired")
    public Result<List<ExpressPackage>> getExpiredPackages() {
        List<ExpressPackage> list = expressPackageService.getExpiredPackages();
        return Result.success(list);
    }
    
    @PostMapping("/mark-expired/{id}")
    public Result<Void> markAsExpired(@PathVariable Long id) {
        expressPackageService.markAsExpired(id);
        return Result.success();
    }
}
