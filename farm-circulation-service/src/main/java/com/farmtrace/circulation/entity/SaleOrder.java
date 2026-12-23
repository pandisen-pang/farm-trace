package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售记录
 */
@Data
@TableName("t_sale_order")
public class SaleOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 经销商ID */
    private Long dealerId;

    /** 包装ID */
    private Long packageId;

    /** 数量 */
    private BigDecimal quantity;

    /** 金额 */
    private BigDecimal amount;

    /** 销售时间 */
    private LocalDateTime saleDate;

    /** 创建时间 */
    private LocalDateTime createTime;
}
