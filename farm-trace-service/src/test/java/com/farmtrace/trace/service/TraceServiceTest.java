package com.farmtrace.trace.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * TraceService 单元测试（Mockito 模拟 Mapper 与 Feign Client，不启动 Spring 容器）
 */
@ExtendWith(MockitoExtension.class)
class TraceServiceTest {

    @Mock
    private TraceCodeMapper traceCodeMapper;
    @Mock
    private TraceEventMapper traceEventMapper;
    @Mock
    private ScanLogMapper scanLogMapper;
    @Mock
    private ProductionClient productionClient;
    @Mock
    private CirculationClient circulationClient;

    @InjectMocks
    private TraceService traceService;

    private TraceCode mockCode() {
        TraceCode tc = new TraceCode();
        tc.setTraceCode("FT2026000001");
        tc.setBatchId(1L);
        tc.setPackageId(1L);
        tc.setStatus("正常");
        tc.setScanCount(2);
        return tc;
    }

    @Test
    @SuppressWarnings("unchecked")
    void query_shouldAssembleFullChain() {
        when(traceCodeMapper.selectOne(any())).thenReturn(mockCode());

        Map<String, Object> prod = new HashMap<>();
        prod.put("batch", Map.of("batchNo", "BATCH2026001"));
        prod.put("product", Map.of("productName", "红富士苹果"));
        prod.put("records", List.of(Map.of("recordType", "施肥")));
        when(productionClient.batchDetail(1L)).thenReturn(R.ok(prod));

        Map<String, Object> circ = new HashMap<>();
        circ.put("nodes", List.of(Map.of("nodeType", "出库")));
        circ.put("logistics", List.of(Map.of("logisticsNo", "LG2026001")));
        when(circulationClient.byBatch(1L)).thenReturn(R.ok(circ));

        when(traceEventMapper.selectList(any(Wrapper.class))).thenReturn(List.of(new TraceEvent()));

        Map<String, Object> data = traceService.query("FT2026000001");

        assertEquals("FT2026000001", data.get("traceCode"));
        assertEquals(2, data.get("scanCount"));
        assertNotNull(data.get("batch"));
        assertNotNull(data.get("product"));
        assertEquals(1, ((List<?>) data.get("nodes")).size());
        assertEquals(1, ((List<?>) data.get("events")).size());
        assertTrue(!data.containsKey("productionError"));
    }

    @Test
    void query_unknownCode_shouldThrowBusinessException() {
        when(traceCodeMapper.selectOne(any())).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> traceService.query("NOT_EXIST"));
        assertEquals(404, ex.getCode());
        assertTrue(ex.getMessage().contains("溯源码不存在"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void query_whenProductionDown_shouldReturnPartialDataWithError() {
        when(traceCodeMapper.selectOne(any())).thenReturn(mockCode());
        when(productionClient.batchDetail(1L)).thenThrow(new RuntimeException("connect refused"));
        when(circulationClient.byBatch(1L)).thenReturn(R.ok(Map.of("nodes", List.of())));
        when(traceEventMapper.selectList(any(Wrapper.class))).thenReturn(List.of());

        Map<String, Object> data = traceService.query("FT2026000001");

        assertEquals("FT2026000001", data.get("traceCode"));
        assertTrue(data.containsKey("productionError"));
        assertTrue(data.containsKey("circulationError") == false);
    }

    @Test
    void logScan_shouldInsertLogAndIncrementCount() {
        TraceCode tc = mockCode();
        tc.setScanCount(5);
        when(traceCodeMapper.incrementScanCount("FT2026000001")).thenReturn(1);
        when(scanLogMapper.insert(any(ScanLog.class))).thenReturn(1);
        when(traceCodeMapper.selectOne(any())).thenReturn(tc);

        int count = traceService.logScan("FT2026000001", "127.0.0.1", "junit");

        assertEquals(5, count);
    }

    @Test
    void logScan_unknownCode_shouldReturnZero() {
        when(traceCodeMapper.incrementScanCount("NONE")).thenReturn(0);
        assertEquals(0, traceService.logScan("NONE", "127.0.0.1", "junit"));
    }
}
