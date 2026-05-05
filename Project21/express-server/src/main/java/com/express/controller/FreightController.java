package com.express.controller;

import com.express.common.Result;
import com.express.service.FreightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/freight")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FreightController {
    
    private final FreightService freightService;
    
    @PostMapping("/calculate")
    public Result<Double> calculateFreight(
            @RequestParam String expressCompany,
            @RequestParam Double weight,
            @RequestParam(required = false, defaultValue = "普通") String packageType) {
        double freight = freightService.calculateFreight(expressCompany, weight, packageType);
        return Result.success(freight);
    }
    
    @GetMapping("/companies")
    public Result<Map<String, Object>> getCompanies() {
        Map<String, Object> result = new HashMap<>();
        String[] companies = {"顺丰", "中通", "圆通", "申通", "韵达", "EMS", "其他"};
        String[] packageTypes = {"普通", "易碎品", "贵重物品"};
        result.put("companies", companies);
        result.put("packageTypes", packageTypes);
        return Result.success(result);
    }
}
