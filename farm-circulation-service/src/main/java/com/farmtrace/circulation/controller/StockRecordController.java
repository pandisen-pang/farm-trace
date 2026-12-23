package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.circulation.entity.StockRecord;
import com.farmtrace.circulation.mapper.StockRecordMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * StockRecord 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/stock")
public class StockRecordController extends SimpleCrudController<StockRecord> {

    private final StockRecordMapper stockRecordMapper;

    public StockRecordController(StockRecordMapper stockRecordMapper) {
        this.stockRecordMapper = stockRecordMapper;
    }

    @Override
    protected BaseMapper<StockRecord> mapper() {
        return stockRecordMapper;
    }
}
