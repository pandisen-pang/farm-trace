package com.farmtrace.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 溯源事件（时间轴）
 */
@Data
@TableName("t_trace_event")
public class TraceEvent {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 溯源码 */
    private String traceCode;

    /** 事件类型：生产/检测/加工/仓储/物流/销售 */
    private String eventType;

    /** 事件时间 */
    private LocalDateTime eventTime;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 关联业务ID */
    private Long linkId;

    /** 创建时间 */
    private LocalDateTime createTime;
}
