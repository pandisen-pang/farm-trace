package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.InputMaterial;
import com.farmtrace.production.mapper.InputMaterialMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * InputMaterial 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/material")
public class InputMaterialController extends SimpleCrudController<InputMaterial> {

    private final InputMaterialMapper inputMaterialMapper;

    public InputMaterialController(InputMaterialMapper inputMaterialMapper) {
        this.inputMaterialMapper = inputMaterialMapper;
    }

    @Override
    protected BaseMapper<InputMaterial> mapper() {
        return inputMaterialMapper;
    }
}
