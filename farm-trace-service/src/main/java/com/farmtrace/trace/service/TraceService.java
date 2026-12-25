package com.farmtrace.trace.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.exception.BusinessException;
import com.farmtrace.common.result.R;
import com.farmtrace.trace.client.CirculationClient;
import com.farmtrace.trace.client.ProductionClient;
import com.farmtrace.trace.entity.ScanLog;
import com.farmtrace.trace.entity.TraceCode;
import com.farmtrace.trace.entity.TraceEvent;
import com.farmtrace.trace.mapper.ScanLogMapper;
import com.farmtrace.trace.mapper.TraceCodeMapper;
import com.farmtrace.trace.mapper.TraceEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 溯源核心业务：
 * 1）扫码查询时通过 OpenFeign 聚合生产服务与流通服务的数据；
 * 2）查询结果用 Caffeine 缓存，减少重复扫码对下游服务的压力；
 * 3）生成溯源码时写入溯源事件。
 */
@Service
public class TraceService {

    private static final Logger log = LoggerFactory.getLogger(TraceService.class);

    private final TraceCodeMapper traceCodeMapper;
    private final TraceEventMapper traceEventMapper;
    private final ScanLogMapper scanLogMapper;
    private final ProductionClient productionClient;
    private final CirculationClient circulationClient;

    public TraceService(TraceCodeMapper traceCodeMapper,
                        TraceEventMapper traceEventMapper,
                        ScanLogMapper scanLogMapper,
                        ProductionClient productionClient,
                        CirculationClient circulationClient) {
        this.traceCodeMapper = traceCodeMapper;
        this.traceEventMapper = traceEventMapper;
        this.scanLogMapper = scanLogMapper;
        this.productionClient = productionClient;
        this.circulationClient = circulationClient;
    }

    /**
     * 扫码查询全链路溯源信息（结果缓存 5 分钟）
     * <p>unless：只要某个下游服务调用失败、结果里带了 productionError / circulationError，
     * 就不写入缓存，避免“降级结果被缓存 5 分钟”，导致下游恢复后仍返回残缺数据。</p>
     */
    @Cacheable(value = "trace", key = "#code",
            unless = "#result['productionError'] != null or #result['circulationError'] != null")
    public Map<String, Object> query(String code) {
        TraceCode tc = traceCodeMapper.selectOne(
                Wrappers.<TraceCode>lambdaQuery().eq(TraceCode::getTraceCode, code));
        if (tc == null) {
            throw new BusinessException(404, "溯源码不存在或已失效：" + code);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("traceCode", tc.getTraceCode());
        data.put("status", tc.getStatus());
        data.put("scanCount", tc.getScanCount());
        data.put("batchId", tc.getBatchId());
        data.put("packageId", tc.getPackageId());

        // 远程调用生产服务
        try {
            R<Map<String, Object>> resp = productionClient.batchDetail(tc.getBatchId());
            Map<String, Object> pd = resp == null ? null : resp.getData();
            if (pd != null) {
                data.put("batch", pd.get("batch"));
                data.put("product", pd.get("product"));
                data.put("base", pd.get("base"));
                data.put("farmer", pd.get("farmer"));
                data.put("records", pd.get("records"));
                data.put("inspections", pd.get("inspections"));
            }
        } catch (Exception e) {
            log.warn("调用生产服务失败：{}", e.getMessage());
            data.put("productionError", e.getMessage());
        }

        // 远程调用流通服务
        try {
            R<Map<String, Object>> resp = circulationClient.byBatch(tc.getBatchId());
            Map<String, Object> cd = resp == null ? null : resp.getData();
            if (cd != null) {
                data.put("processes", cd.get("processes"));
                data.put("packages", cd.get("packages"));
                data.put("sales", cd.get("sales"));
                data.put("logistics", cd.get("logistics"));
                data.put("nodes", cd.get("nodes"));
                data.put("dealer", cd.get("dealer"));
            }
        } catch (Exception e) {
            log.warn("调用流通服务失败：{}", e.getMessage());
            data.put("circulationError", e.getMessage());
        }

        List<TraceEvent> events = traceEventMapper.selectList(
                Wrappers.<TraceEvent>lambdaQuery()
                        .eq(TraceEvent::getTraceCode, code)
                        .orderByAsc(TraceEvent::getEventTime));
        data.put("events", events);
        return data;
    }

    /**
     * 生成溯源码，并写入首条溯源事件
     */
    @CacheEvict(value = "trace", allEntries = true)
    public TraceCode generate(Long batchId, Long packageId) {
        if (batchId == null) {
            throw new BusinessException("batchId 不能为空");
        }
        String code = "FT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100, 999);

        TraceCode tc = new TraceCode();
        tc.setTraceCode(code);
        tc.setBatchId(batchId);
        tc.setPackageId(packageId);
        tc.setStatus("正常");
        tc.setScanCount(0);
        tc.setQrContent("http://localhost:8080/index.html?code=" + code);
        traceCodeMapper.insert(tc);

        TraceEvent event = new TraceEvent();
        event.setTraceCode(code);
        event.setEventType("溯源");
        event.setEventTime(LocalDateTime.now());
        event.setTitle("溯源码生成");
        event.setContent("批次 " + batchId + " 的溯源档案已生成，扫码可查看全链路信息");
        event.setLinkId(batchId);
        traceEventMapper.insert(event);
        return tc;
    }

    /**
     * 记录查询日志并原子累加查询次数，返回累加后的次数（供接口实时回填，避免缓存里是旧值）
     */
    public int logScan(String code, String ip, String userAgent) {
        // 先原子自增：返回 0 说明溯源码不存在，避免“先读后写”在并发下丢失计数
        int updated = traceCodeMapper.incrementScanCount(code);
        if (updated == 0) {
            return 0;
        }
        ScanLog scanLog = new ScanLog();
        scanLog.setTraceCode(code);
        scanLog.setScanTime(LocalDateTime.now());
        scanLog.setIp(ip);
        scanLog.setRegion("未知");
        scanLog.setUserAgent(userAgent);
        scanLogMapper.insert(scanLog);

        TraceCode after = traceCodeMapper.selectOne(
                Wrappers.<TraceCode>lambdaQuery().eq(TraceCode::getTraceCode, code));
        return after == null || after.getScanCount() == null ? 1 : after.getScanCount();
    }

    /**
     * 溯源事件列表
     */
    public List<TraceEvent> events(String code) {
        return traceEventMapper.selectList(
                Wrappers.<TraceEvent>lambdaQuery()
                        .eq(TraceEvent::getTraceCode, code)
                        .orderByAsc(TraceEvent::getEventTime));
    }

    /**
     * 追加一条溯源事件（供生产、加工等环节调用）
     */
    @CacheEvict(value = "trace", key = "#code")
    public TraceEvent addEvent(String code, String eventType, String title, String content, Long linkId) {
        TraceEvent event = new TraceEvent();
        event.setTraceCode(code);
        event.setEventType(eventType);
        event.setEventTime(LocalDateTime.now());
        event.setTitle(title);
        event.setContent(content);
        event.setLinkId(linkId);
        traceEventMapper.insert(event);
        return event;
    }

    /**
     * 监管数据看板统计：溯源码数、扫码量、批次总数、最近 7 天趋势、热门前 10、事件类型分布
     */
    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("traceCodeCount", traceCodeMapper.selectCount(Wrappers.<TraceCode>emptyWrapper()));
        data.put("scanLogCount", scanLogMapper.selectCount(Wrappers.<ScanLog>emptyWrapper()));
        data.put("scanTotal", traceCodeMapper.sumScanCount());
        data.put("eventCount", traceEventMapper.selectCount(Wrappers.<TraceEvent>emptyWrapper()));

        // SQL 按日期倒序取最近 7 天，图表需要升序，这里反转一次
        List<Map<String, Object>> daily = new ArrayList<>(scanLogMapper.scansByDay());
        Collections.reverse(daily);
        data.put("dailyScans", daily);
        data.put("topCodes", scanLogMapper.topCodes());
        data.put("eventTypes", traceEventMapper.countByType());

        try {
            R<Long> resp = productionClient.batchCount();
            data.put("batchCount", resp == null ? null : resp.getData());
        } catch (Exception e) {
            log.warn("获取批次总数失败：{}", e.getMessage());
            data.put("batchCount", null);
        }
        return data;
    }
}
