package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产批次
 */
@Data
@TableName("t_batch")
public class Batch {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次号 */
    private String batchNo;

    /** 产品ID */
    private Long productId;

    /** 基地ID */
    private Long baseId;

    /** 农户ID */
    private Long farmerId;

    /** 种植/开始时间 */
    private LocalDateTime plantDate;

    /** 采收时间 */
    private LocalDateTime harvestDate;

    /** 产量 */
    private BigDecimal quantity;

    /** 单位 */
    private String unit;

    /** 状态：种植中/已采收/已加工 */
    private String status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
