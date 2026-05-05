package com.billiard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Table;
import com.billiard.mapper.TableMapper;
import com.billiard.service.TableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableServiceImpl extends ServiceImpl<TableMapper, Table> implements TableService {

    @Override
    public Page<Table> pageTable(Integer current, Integer size, String tableNo, String type, Integer status) {
        Page<Table> page = new Page<>(current, size);
        LambdaQueryWrapper<Table> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(tableNo)) {
            wrapper.like(Table::getTableNo, tableNo);
        }
        if (StringUtils.hasText(type)) {
            wrapper.eq(Table::getType, type);
        }
        if (status != null) {
            wrapper.eq(Table::getStatus, status);
        }
        wrapper.orderByAsc(Table::getTableNo);
        
        return this.page(page, wrapper);
    }

    @Override
    public List<Table> listAvailableTables() {
        return this.list(new LambdaQueryWrapper<Table>()
                .eq(Table::getStatus, 0)
                .eq(Table::getDeleted, 0)
                .orderByAsc(Table::getTableNo));
    }

    @Override
    public List<Table> listAllTables() {
        return this.list(new LambdaQueryWrapper<Table>()
                .eq(Table::getDeleted, 0)
                .orderByAsc(Table::getTableNo));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createTable(Table table) {
        Table exist = this.getOne(new LambdaQueryWrapper<Table>()
                .eq(Table::getTableNo, table.getTableNo()));
        if (exist != null) {
            throw new IllegalArgumentException("球桌编号已存在");
        }
        
        table.setStatus(0);
        table.setDeleted(0);
        
        return this.save(table);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTable(Table table) {
        Table exist = this.getById(table.getId());
        if (exist == null) {
            throw new IllegalArgumentException("球桌不存在");
        }
        
        Table sameNo = this.getOne(new LambdaQueryWrapper<Table>()
                .eq(Table::getTableNo, table.getTableNo())
                .ne(Table::getId, table.getId()));
        if (sameNo != null) {
            throw new IllegalArgumentException("球桌编号已存在");
        }
        
        return this.updateById(table);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTable(Long id) {
        Table table = this.getById(id);
        if (table == null) {
            throw new IllegalArgumentException("球桌不存在");
        }
        if (table.getStatus() == 1) {
            throw new IllegalArgumentException("球桌正在使用中，无法删除");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTableStatus(Long tableId, Integer status) {
        Table table = this.getById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("球桌不存在");
        }
        table.setStatus(status);
        return this.updateById(table);
    }
}
