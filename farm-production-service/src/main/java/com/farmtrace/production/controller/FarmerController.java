package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Farmer;
import com.farmtrace.production.mapper.FarmerMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Farmer 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/farmer")
public class FarmerController extends SimpleCrudController<Farmer> {

    private final FarmerMapper farmerMapper;

    public FarmerController(FarmerMapper farmerMapper) {
        this.farmerMapper = farmerMapper;
    }

    @Override
    protected BaseMapper<Farmer> mapper() {
        return farmerMapper;
    }
}
