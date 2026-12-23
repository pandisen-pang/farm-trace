package com.farmtrace.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志
 */
@Data
@TableName("t_operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人 */
    private Long userId;

    /** 模块 */
    private String module;

    /** 动作 */
    private String action;

    /** IP */
    private String ip;

    /** 创建时间 */
    private LocalDateTime createTime;
}
