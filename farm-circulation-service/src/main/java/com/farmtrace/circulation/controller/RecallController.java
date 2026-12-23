package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.circulation.entity.Recall;
import com.farmtrace.circulation.mapper.RecallMapper;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 召回记录接口
 */
@RestController
@RequestMapping("/api/recall")
public class RecallController extends SimpleCrudController<Recall> {

    private final RecallMapper recallMapper;

    public RecallController(RecallMapper recallMapper) {
        this.recallMapper = recallMapper;
    }

    @Override
    protected BaseMapper<Recall> mapper() {
        return recallMapper;
    }

    /** 某个批次的召回记录 */
    @GetMapping("/by-batch/{batchId}")
    public R<List<Recall>> byBatch(@PathVariable Long batchId) {
        return R.ok(recallMapper.selectList(
                Wrappers.<Recall>lambdaQuery()
                        .eq(Recall::getBatchId, batchId)
                        .orderByDesc(Recall::getRecallTime)));
    }
}
