package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.circulation.entity.ProductPackage;
import com.farmtrace.circulation.mapper.ProductPackageMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ProductPackage 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/package")
public class ProductPackageController extends SimpleCrudController<ProductPackage> {

    private final ProductPackageMapper productPackageMapper;

    public ProductPackageController(ProductPackageMapper productPackageMapper) {
        this.productPackageMapper = productPackageMapper;
    }

    @Override
    protected BaseMapper<ProductPackage> mapper() {
        return productPackageMapper;
    }
}
