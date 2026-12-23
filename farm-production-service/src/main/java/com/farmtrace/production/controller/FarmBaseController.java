package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.FarmBase;
import com.farmtrace.production.mapper.FarmBaseMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FarmBase 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/base")
public class FarmBaseController extends SimpleCrudController<FarmBase> {

    private final FarmBaseMapper farmBaseMapper;

    public FarmBaseController(FarmBaseMapper farmBaseMapper) {
        this.farmBaseMapper = farmBaseMapper;
    }

    @Override
    protected BaseMapper<FarmBase> mapper() {
        return farmBaseMapper;
    }
}
