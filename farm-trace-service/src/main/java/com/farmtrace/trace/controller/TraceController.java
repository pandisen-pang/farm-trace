package com.farmtrace.trace.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.result.R;
import com.farmtrace.trace.entity.TraceCode;
import com.farmtrace.trace.entity.TraceEvent;
import com.farmtrace.trace.mapper.TraceCodeMapper;
import com.farmtrace.trace.service.TraceService;
import com.farmtrace.trace.util.QrCodeUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 溯源查询接口。
 * <p>注意：这里没有继承通用 CRUD 控制器，因为扫码查询用的是 /api/trace/{code}，
 * 与基类的 /{id} 会产生“ambiguous mapping”冲突。</p>
 */
@RestController
@RequestMapping("/api/trace")
public class TraceController {

    private final TraceCodeMapper traceCodeMapper;
    private final TraceService traceService;

    public TraceController(TraceCodeMapper traceCodeMapper, TraceService traceService) {
        this.traceCodeMapper = traceCodeMapper;
        this.traceService = traceService;
    }

    /**
     * 扫码查询：GET /api/trace/{溯源码}
     */
    @GetMapping("/{code}")
    public R<Map<String, Object>> query(@PathVariable String code, HttpServletRequest request) {
        int scanCount = traceService.logScan(code, clientIp(request), request.getHeader("User-Agent"));
        // 复制一份再回填最新扫码次数，避免直接修改缓存中的对象
        Map<String, Object> data = new LinkedHashMap<>(traceService.query(code));
        if (scanCount > 0) {
            data.put("scanCount", scanCount);
        }
        return R.ok(data);
    }

    /**
     * 溯源码二维码图片：GET /api/trace/qr/{溯源码}，返回 PNG 流
     */
    @GetMapping("/qr/{code}")
    public ResponseEntity<byte[]> qr(@PathVariable String code) {
        TraceCode tc = traceCodeMapper.selectOne(
                Wrappers.<TraceCode>lambdaQuery().eq(TraceCode::getTraceCode, code));
        if (tc == null) {
            return ResponseEntity.notFound().build();
        }
        String content = (tc.getQrContent() == null || tc.getQrContent().isBlank()) ? code : tc.getQrContent();
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .header("Cache-Control", "no-store")
                .body(QrCodeUtil.png(content, 300));
    }

    /**
     * 溯源码列表（管理端）
     */
    @GetMapping("/list")
    public R<List<TraceCode>> list() {
        return R.ok(traceCodeMapper.selectList(Wrappers.<TraceCode>emptyWrapper()));
    }

    /**
     * 监管数据看板统计：GET /api/trace/stats
     */
    @GetMapping("/stats")
    public R<Map<String, Object>> stats() {
        return R.ok(traceService.stats());
    }

    /**
     * 生成溯源码：POST /api/trace/generate?batchId=1&packageId=1
     */
    @PostMapping("/generate")
    public R<TraceCode> generate(@RequestParam Long batchId,
                                 @RequestParam(required = false) Long packageId) {
        return R.ok(traceService.generate(batchId, packageId));
    }

    /**
     * 某溯源码的事件时间轴
     */
    @GetMapping("/events/{code}")
    public R<List<TraceEvent>> events(@PathVariable String code) {
        return R.ok(traceService.events(code));
    }

    /**
     * 追加溯源事件：POST /api/trace/event?code=xx&eventType=加工&title=xx&content=xx
     */
    @PostMapping("/event")
    public R<TraceEvent> addEvent(@RequestParam String code,
                                  @RequestParam String eventType,
                                  @RequestParam String title,
                                  @RequestParam(required = false) String content,
                                  @RequestParam(required = false) Long linkId) {
        return R.ok(traceService.addEvent(code, eventType, title, content, linkId));
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
