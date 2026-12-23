package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 包装
 */
@Data
@TableName("t_package")
public class ProductPackage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 包装编号 */
    private String packageNo;

    /** 加工批次ID */
    private Long processId;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 数量 */
    private BigDecimal quantity;

    /** 二维码地址 */
    private String qrUrl;

    /** 创建时间 */
    private LocalDateTime createTime;
}
