package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.FarmingRecord;
import com.farmtrace.production.mapper.FarmingRecordMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 农事操作记录接口
 */
@RestController
@RequestMapping("/api/farming")
public class FarmingRecordController extends SimpleCrudController<FarmingRecord> {

    private final FarmingRecordMapper farmingRecordMapper;

    public FarmingRecordController(FarmingRecordMapper farmingRecordMapper) {
        this.farmingRecordMapper = farmingRecordMapper;
    }

    @Override
    protected BaseMapper<FarmingRecord> mapper() {
        return farmingRecordMapper;
    }

    /** 某个批次的全部农事记录（按时间升序） */
    @GetMapping("/by-batch/{batchId}")
    public R<List<FarmingRecord>> byBatch(@PathVariable Long batchId) {
        return R.ok(farmingRecordMapper.selectList(
                Wrappers.<FarmingRecord>lambdaQuery()
                        .eq(FarmingRecord::getBatchId, batchId)
                        .orderByAsc(FarmingRecord::getOperationDate)));
    }
}
