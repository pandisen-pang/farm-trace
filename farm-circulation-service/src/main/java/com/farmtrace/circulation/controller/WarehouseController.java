package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.circulation.entity.Warehouse;
import com.farmtrace.circulation.mapper.WarehouseMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Warehouse 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController extends SimpleCrudController<Warehouse> {

    private final WarehouseMapper warehouseMapper;

    public WarehouseController(WarehouseMapper warehouseMapper) {
        this.warehouseMapper = warehouseMapper;
    }

    @Override
    protected BaseMapper<Warehouse> mapper() {
        return warehouseMapper;
    }
}
