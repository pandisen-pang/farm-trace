package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 召回记录
 */
@Data
@TableName("t_recall")
public class Recall {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 召回单号 */
    private String recallNo;

    /** 批次ID */
    private Long batchId;

    /** 关联溯源码（可为空） */
    private String traceCode;

    /** 召回原因 */
    private String reason;

    /** 召回数量 */
    private BigDecimal quantity;

    /** 单位 */
    private String unit;

    /** 召回时间 */
    private LocalDateTime recallTime;

    /** 状态：进行中/已完成 */
    private String status;

    /** 操作人 */
    private String operator;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
