package com.farmtrace.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 扫码记录
 */
@Data
@TableName("t_scan_log")
public class ScanLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 溯源码 */
    private String traceCode;

    /** 扫码时间 */
    private LocalDateTime scanTime;

    /** IP */
    private String ip;

    /** 归属地 */
    private String region;

    /** 浏览器UA */
    private String userAgent;

    /** 创建时间 */
    private LocalDateTime createTime;
}
