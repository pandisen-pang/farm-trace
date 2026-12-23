package com.farmtrace.trace.client;

import com.farmtrace.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * 远程调用生产服务：获取批次全量档案
 */
@FeignClient(name = "farm-production-service")
public interface ProductionClient {

    @GetMapping("/api/batch/{id}/detail")
    R<Map<String, Object>> batchDetail(@PathVariable("id") Long id);

    /** 批次总数（监管看板用） */
    @GetMapping("/api/batch/count")
    R<Long> batchCount();
}
