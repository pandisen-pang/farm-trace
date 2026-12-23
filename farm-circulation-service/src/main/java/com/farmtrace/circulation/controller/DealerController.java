package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.circulation.entity.Dealer;
import com.farmtrace.circulation.mapper.DealerMapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dealer 管理接口（继承通用 CRUD，自动获得 list / detail / save / update / delete）
 */
@RestController
@RequestMapping("/api/dealer")
public class DealerController extends SimpleCrudController<Dealer> {

    private final DealerMapper dealerMapper;

    public DealerController(DealerMapper dealerMapper) {
        this.dealerMapper = dealerMapper;
    }

    @Override
    protected BaseMapper<Dealer> mapper() {
        return dealerMapper;
    }
}
