package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Plot;
import com.farmtrace.production.mapper.PlotMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Plot 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/plot")
public class PlotController extends SimpleCrudController<Plot> {

    private final PlotMapper plotMapper;

    public PlotController(PlotMapper plotMapper) {
        this.plotMapper = plotMapper;
    }

    @Override
    protected BaseMapper<Plot> mapper() {
        return plotMapper;
    }
}
