package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.circulation.entity.Dealer;
import com.farmtrace.circulation.entity.Logistics;
import com.farmtrace.circulation.entity.LogisticsNode;
import com.farmtrace.circulation.entity.ProcessBatch;
import com.farmtrace.circulation.entity.ProductPackage;
import com.farmtrace.circulation.entity.SaleOrder;
import com.farmtrace.circulation.mapper.DealerMapper;
import com.farmtrace.circulation.mapper.LogisticsMapper;
import com.farmtrace.circulation.mapper.LogisticsNodeMapper;
import com.farmtrace.circulation.mapper.ProcessBatchMapper;
import com.farmtrace.circulation.mapper.ProductPackageMapper;
import com.farmtrace.circulation.mapper.SaleOrderMapper;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 加工批次接口。
 * <p>提供按原料批次聚合“加工—包装—销售—物流”的接口，供溯源服务远程调用。</p>
 */
@RestController
@RequestMapping("/api/process")
public class ProcessBatchController extends SimpleCrudController<ProcessBatch> {

    private final ProcessBatchMapper processMapper;
    private final ProductPackageMapper packageMapper;
    private final SaleOrderMapper saleMapper;
    private final DealerMapper dealerMapper;
    private final LogisticsMapper logisticsMapper;
    private final LogisticsNodeMapper nodeMapper;

    public ProcessBatchController(ProcessBatchMapper processMapper,
                                  ProductPackageMapper packageMapper,
                                  SaleOrderMapper saleMapper,
                                  DealerMapper dealerMapper,
                                  LogisticsMapper logisticsMapper,
                                  LogisticsNodeMapper nodeMapper) {
        this.processMapper = processMapper;
        this.packageMapper = packageMapper;
        this.saleMapper = saleMapper;
        this.dealerMapper = dealerMapper;
        this.logisticsMapper = logisticsMapper;
        this.nodeMapper = nodeMapper;
    }

    @Override
    protected BaseMapper<ProcessBatch> mapper() {
        return processMapper;
    }

    /**
     * 按原料批次聚合流通信息
     */
    @GetMapping("/by-batch/{batchId}")
    public R<Map<String, Object>> byBatch(@PathVariable Long batchId) {
        Map<String, Object> data = new LinkedHashMap<>();
        List<ProcessBatch> processes = processMapper.selectList(
                Wrappers.<ProcessBatch>lambdaQuery()
                        .eq(ProcessBatch::getBatchId, batchId)
                        .orderByDesc(ProcessBatch::getProcessDate));
        data.put("processes", processes);

        if (processes.isEmpty()) {
            data.put("packages", List.of());
            data.put("sales", List.of());
            data.put("logistics", List.of());
            data.put("nodes", List.of());
            data.put("dealer", null);
            return R.ok(data);
        }

        List<Long> processIds = processes.stream().map(ProcessBatch::getId).toList();
        List<ProductPackage> packages = packageMapper.selectList(
                Wrappers.<ProductPackage>lambdaQuery().in(ProductPackage::getProcessId, processIds));
        data.put("packages", packages);

        List<SaleOrder> sales = new ArrayList<>();
        if (!packages.isEmpty()) {
            List<Long> packageIds = packages.stream().map(ProductPackage::getId).toList();
            sales = saleMapper.selectList(
                    Wrappers.<SaleOrder>lambdaQuery().in(SaleOrder::getPackageId, packageIds));
        }
        data.put("sales", sales);

        Dealer dealer = null;
        List<Logistics> logisticsList = List.of();
        List<LogisticsNode> nodes = List.of();
        if (!sales.isEmpty() && sales.get(0).getDealerId() != null) {
            dealer = dealerMapper.selectById(sales.get(0).getDealerId());
            if (dealer != null) {
                logisticsList = logisticsMapper.selectList(
                        Wrappers.<Logistics>lambdaQuery().eq(Logistics::getDealerId, dealer.getId()));
            }
        }
        if (!logisticsList.isEmpty()) {
            List<Long> logisticsIds = logisticsList.stream().map(Logistics::getId).collect(Collectors.toList());
            nodes = nodeMapper.selectList(
                    Wrappers.<LogisticsNode>lambdaQuery()
                            .in(LogisticsNode::getLogisticsId, logisticsIds)
                            .orderByAsc(LogisticsNode::getNodeTime));
        }
        data.put("dealer", dealer);
        data.put("logistics", logisticsList);
        data.put("nodes", nodes);
        return R.ok(data);
    }
}
