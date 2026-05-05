package com.express.service;

import cn.hutool.core.util.RandomUtil;
import com.express.entity.ExpressPackage;
import com.express.mapper.ExpressPackageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PickupCodeService {
    
    @Value("${express.pickup-code-prefix:EX}")
    private String prefix;
    
    private final ExpressPackageMapper expressPackageMapper;
    
    public String generatePickupCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("MMdd"));
        String code;
        int attempts = 0;
        do {
            code = prefix + datePart + RandomUtil.randomNumbers(4);
            attempts++;
        } while (attempts < 100 && existsByPickupCode(code));
        
        return code;
    }
    
    private boolean existsByPickupCode(String pickupCode) {
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpressPackage::getPickupCode, pickupCode)
               .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE);
        return expressPackageMapper.selectCount(wrapper) > 0;
    }
}
