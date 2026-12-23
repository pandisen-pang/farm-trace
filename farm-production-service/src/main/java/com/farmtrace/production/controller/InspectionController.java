package com.farmtrace.production.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.exception.BusinessException;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import com.farmtrace.production.entity.Inspection;
import com.farmtrace.production.mapper.InspectionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 质量检测报告接口
 */
@RestController
@RequestMapping("/api/inspection")
public class InspectionController extends SimpleCrudController<Inspection> {

    private static final List<String> ALLOWED_EXT = List.of(".pdf", ".jpg", ".jpeg", ".png");

    private final InspectionMapper inspectionMapper;

    @Value("${farm.upload-dir:./uploads}")
    private String uploadDir;

    public InspectionController(InspectionMapper inspectionMapper) {
        this.inspectionMapper = inspectionMapper;
    }

    @Override
    protected BaseMapper<Inspection> mapper() {
        return inspectionMapper;
    }

    /** 某个批次的检测报告 */
    @GetMapping("/by-batch/{batchId}")
    public R<List<Inspection>> byBatch(@PathVariable Long batchId) {
        return R.ok(inspectionMapper.selectList(
                Wrappers.<Inspection>lambdaQuery()
                        .eq(Inspection::getBatchId, batchId)
                        .orderByDesc(Inspection::getInspectDate)));
    }

    /**
     * 上传检测报告文件，返回可访问的相对地址（如 /files/2026/12/xxx.pdf）。
     * 调用方拿到 url 后再调 POST /api/inspection 保存检测记录（reportUrl 填这个地址）。
     */
    @PostMapping("/upload")
    public R<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(required = false) Long batchId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.')).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("仅支持 pdf / jpg / png 格式");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new BusinessException("文件大小不能超过 10MB");
        }
        try {
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            Path dir = Paths.get(uploadDir, datePath).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String newName = UUID.randomUUID().toString().replace("-", "") + ext;
            file.transferTo(dir.resolve(newName).toFile());

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("url", "/files/" + datePath + "/" + newName);
            data.put("fileName", original);
            data.put("size", file.getSize());
            data.put("batchId", batchId);
            return R.ok(data);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败：" + e.getMessage());
        }
    }
}
