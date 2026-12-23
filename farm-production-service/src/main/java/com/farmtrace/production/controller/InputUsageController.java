package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.InputUsage;
import com.farmtrace.production.mapper.InputUsageMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * InputUsage 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/usage")
public class InputUsageController extends SimpleCrudController<InputUsage> {

    private final InputUsageMapper inputUsageMapper;

    public InputUsageController(InputUsageMapper inputUsageMapper) {
        this.inputUsageMapper = inputUsageMapper;
    }

    @Override
    protected BaseMapper<InputUsage> mapper() {
        return inputUsageMapper;
    }
}
