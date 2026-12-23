package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出入库记录
 */
@Data
@TableName("t_stock_record")
public class StockRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 仓库ID */
    private Long warehouseId;

    /** 包装ID */
    private Long packageId;

    /** 类型：IN/OUT */
    private String stockType;

    /** 数量 */
    private BigDecimal quantity;

    /** 时间 */
    private LocalDateTime stockDate;

    /** 操作人 */
    private String operator;

    /** 创建时间 */
    private LocalDateTime createTime;
}
