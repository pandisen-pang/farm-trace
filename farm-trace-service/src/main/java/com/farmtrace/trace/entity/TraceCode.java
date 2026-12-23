package com.farmtrace.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 溯源码
 */
@Data
@TableName("t_trace_code")
public class TraceCode {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 溯源码 */
    private String traceCode;

    /** 批次ID */
    private Long batchId;

    /** 包装ID */
    private Long packageId;

    /** 二维码内容 */
    private String qrContent;

    /** 状态：正常/已作废 */
    private String status;

    /** 扫码次数 */
    private Integer scanCount;

    /** 创建时间 */
    private LocalDateTime createTime;
}
