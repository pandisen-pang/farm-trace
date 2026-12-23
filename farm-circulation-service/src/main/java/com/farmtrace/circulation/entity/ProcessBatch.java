package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 加工批次
 */
@Data
@TableName("t_process_batch")
public class ProcessBatch {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 加工单号 */
    private String processNo;

    /** 原料批次ID */
    private Long batchId;

    /** 加工企业ID */
    private Long enterpriseId;

    /** 加工时间 */
    private LocalDateTime processDate;

    /** 加工方式：清洗/分级/包装 */
    private String processType;

    /** 规格 */
    private String spec;

    /** 数量 */
    private BigDecimal quantity;

    /** 操作人 */
    private String operator;

    /** 创建时间 */
    private LocalDateTime createTime;
}
