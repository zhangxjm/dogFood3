package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.entity.Table;

import java.util.List;

public interface TableService extends IService<Table> {
    
    Page<Table> pageTable(Integer current, Integer size, String tableNo, String type, Integer status);
    
    List<Table> listAvailableTables();
    
    List<Table> listAllTables();
    
    boolean createTable(Table table);
    
    boolean updateTable(Table table);
    
    boolean deleteTable(Long id);
    
    boolean updateTableStatus(Long tableId, Integer status);
}
