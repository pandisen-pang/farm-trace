package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 地块
 */
@Data
@TableName("t_plot")
public class Plot {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 地块编码 */
    private String plotCode;

    /** 所属基地 */
    private Long baseId;

    /** 地块名称 */
    private String plotName;

    /** 面积（亩） */
    private BigDecimal area;

    /** 种植作物 */
    private String crop;

    /** 创建时间 */
    private LocalDateTime createTime;
}
