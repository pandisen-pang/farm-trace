package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Category;
import com.farmtrace.production.mapper.CategoryMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Category 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController extends SimpleCrudController<Category> {

    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    protected BaseMapper<Category> mapper() {
        return categoryMapper;
    }
}
