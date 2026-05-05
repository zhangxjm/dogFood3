package com.express.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class FreightService {
    
    private static final Map<String, Double> BASE_PRICES = new HashMap<>();
    private static final Map<String, Double> WEIGHT_PRICES = new HashMap<>();
    
    static {
        BASE_PRICES.put("顺丰", 18.0);
        BASE_PRICES.put("中通", 12.0);
        BASE_PRICES.put("圆通", 12.0);
        BASE_PRICES.put("申通", 12.0);
        BASE_PRICES.put("韵达", 12.0);
        BASE_PRICES.put("EMS", 15.0);
        BASE_PRICES.put("其他", 10.0);
        
        WEIGHT_PRICES.put("顺丰", 6.0);
        WEIGHT_PRICES.put("中通", 5.0);
        WEIGHT_PRICES.put("圆通", 5.0);
        WEIGHT_PRICES.put("申通", 5.0);
        WEIGHT_PRICES.put("韵达", 5.0);
        WEIGHT_PRICES.put("EMS", 4.0);
        WEIGHT_PRICES.put("其他", 3.0);
    }
    
    public double calculateFreight(String expressCompany, double weight, String packageType) {
        double basePrice = BASE_PRICES.getOrDefault(expressCompany, BASE_PRICES.get("其他"));
        double weightPrice = WEIGHT_PRICES.getOrDefault(expressCompany, WEIGHT_PRICES.get("其他"));
        
        double totalPrice = basePrice;
        if (weight > 1.0) {
            double extraWeight = Math.ceil(weight - 1.0);
            totalPrice += extraWeight * weightPrice;
        }
        
        if ("易碎品".equals(packageType)) {
            totalPrice *= 1.2;
        } else if ("贵重物品".equals(packageType)) {
            totalPrice *= 1.5;
        }
        
        return BigDecimal.valueOf(totalPrice).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
