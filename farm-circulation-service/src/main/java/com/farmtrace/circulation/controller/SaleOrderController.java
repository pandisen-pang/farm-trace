package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.circulation.entity.SaleOrder;
import com.farmtrace.circulation.mapper.SaleOrderMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SaleOrder 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/sale")
public class SaleOrderController extends SimpleCrudController<SaleOrder> {

    private final SaleOrderMapper saleOrderMapper;

    public SaleOrderController(SaleOrderMapper saleOrderMapper) {
        this.saleOrderMapper = saleOrderMapper;
    }

    @Override
    protected BaseMapper<SaleOrder> mapper() {
        return saleOrderMapper;
    }
}
