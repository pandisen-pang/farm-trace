package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.exception.BusinessException;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Batch;
import com.farmtrace.production.entity.FarmBase;
import com.farmtrace.production.entity.Farmer;
import com.farmtrace.production.entity.FarmingRecord;
import com.farmtrace.production.entity.Inspection;
import com.farmtrace.production.entity.Product;
import com.farmtrace.production.mapper.BatchMapper;
import com.farmtrace.production.mapper.FarmBaseMapper;
import com.farmtrace.production.mapper.FarmerMapper;
import com.farmtrace.production.mapper.FarmingRecordMapper;
import com.farmtrace.production.mapper.InspectionMapper;
import com.farmtrace.production.mapper.ProductMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 生产批次接口。
 * <p>除了通用 CRUD，还提供被溯源服务远程调用的“批次全量档案”接口。</p>
 */
@RestController
@RequestMapping("/api/batch")
public class BatchController extends SimpleCrudController<Batch> {

    private final BatchMapper batchMapper;
    private final ProductMapper productMapper;
    private final FarmBaseMapper baseMapper;
    private final FarmerMapper farmerMapper;
    private final FarmingRecordMapper farmingRecordMapper;
    private final InspectionMapper inspectionMapper;

    public BatchController(BatchMapper batchMapper,
                           ProductMapper productMapper,
                           FarmBaseMapper baseMapper,
                           FarmerMapper farmerMapper,
                           FarmingRecordMapper farmingRecordMapper,
                           InspectionMapper inspectionMapper) {
        this.batchMapper = batchMapper;
        this.productMapper = productMapper;
        this.baseMapper = baseMapper;
        this.farmerMapper = farmerMapper;
        this.farmingRecordMapper = farmingRecordMapper;
        this.inspectionMapper = inspectionMapper;
    }

    @Override
    protected BaseMapper<Batch> mapper() {
        return batchMapper;
    }

    /** 按批次号查询 */
    @GetMapping("/no/{batchNo}")
    public R<Batch> byBatchNo(@PathVariable String batchNo) {
        Batch batch = batchMapper.selectOne(Wrappers.<Batch>lambdaQuery().eq(Batch::getBatchNo, batchNo));
        return R.ok(batch);
    }

    /**
     * 批次全量档案：批次 + 产品 + 基地 + 农户 + 农事记录 + 检测报告
     * <p>供 farm-trace-service 通过 OpenFeign 调用，用于聚合溯源码查询结果。</p>
     */
    @GetMapping("/{id}/detail")
    public R<Map<String, Object>> detailChain(@PathVariable Long id) {
        Batch batch = batchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException(404, "批次不存在：" + id);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("batch", batch);
        data.put("product", batch.getProductId() == null ? null : productMapper.selectById(batch.getProductId()));
        data.put("base", batch.getBaseId() == null ? null : baseMapper.selectById(batch.getBaseId()));
        data.put("farmer", batch.getFarmerId() == null ? null : farmerMapper.selectById(batch.getFarmerId()));

        List<FarmingRecord> records = farmingRecordMapper.selectList(
                Wrappers.<FarmingRecord>lambdaQuery()
                        .eq(FarmingRecord::getBatchId, id)
                        .orderByAsc(FarmingRecord::getOperationDate));
        data.put("records", records);

        List<Inspection> inspections = inspectionMapper.selectList(
                Wrappers.<Inspection>lambdaQuery().eq(Inspection::getBatchId, id));
        data.put("inspections", inspections);
        return R.ok(data);
    }

    /** 按基地查询批次 */
    @GetMapping("/by-base")
    public R<List<Batch>> byBase(@RequestParam Long baseId) {
        return R.ok(batchMapper.selectList(Wrappers.<Batch>lambdaQuery().eq(Batch::getBaseId, baseId)));
    }

    /** 批次总数（监管看板用） */
    @GetMapping("/count")
    public R<Long> count() {
        return R.ok(batchMapper.selectCount(Wrappers.<Batch>emptyWrapper()));
    }
}
