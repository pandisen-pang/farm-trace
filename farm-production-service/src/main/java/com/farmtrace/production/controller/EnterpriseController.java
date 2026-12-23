package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Enterprise;
import com.farmtrace.production.mapper.EnterpriseMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enterprise 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/enterprise")
public class EnterpriseController extends SimpleCrudController<Enterprise> {

    private final EnterpriseMapper enterpriseMapper;

    public EnterpriseController(EnterpriseMapper enterpriseMapper) {
        this.enterpriseMapper = enterpriseMapper;
    }

    @Override
    protected BaseMapper<Enterprise> mapper() {
        return enterpriseMapper;
    }
}
