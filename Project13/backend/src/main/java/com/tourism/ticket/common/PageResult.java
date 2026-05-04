package com.tourism.ticket.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {
    private List<T> records;
    private Long total;
    private Long size;
    private Long current;
    private Long pages;
}