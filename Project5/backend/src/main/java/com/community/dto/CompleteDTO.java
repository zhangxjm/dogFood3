package com.community.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CompleteDTO {
    private String handleDescription;
    private String handleImages;
    private BigDecimal cost;
    private Integer rating;
    private String comment;
}
