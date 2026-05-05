package com.coffeeshop.dto;

import com.coffeeshop.entity.Order;
import com.coffeeshop.entity.OrderItem;
import lombok.Data;

import java.util.List;

@Data
public class OrderDetailDTO {
    private Order order;
    private List<OrderItem> items;
    private String memberName;
    private String memberPhone;
}