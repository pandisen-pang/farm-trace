package com.farmtrace.trace.client;

import com.farmtrace.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * 远程调用流通服务：获取加工、包装、销售与物流信息
 */
@FeignClient(name = "farm-circulation-service")
public interface CirculationClient {

    @GetMapping("/api/process/by-batch/{batchId}")
    R<Map<String, Object>> byBatch(@PathVariable("batchId") Long batchId);
}
