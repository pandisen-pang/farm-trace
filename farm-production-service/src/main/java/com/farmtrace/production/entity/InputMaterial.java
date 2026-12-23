package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 农业投入品
 */
@Data
@TableName("t_input_material")
public class InputMaterial {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投入品编码 */
    private String materialCode;

    /** 名称 */
    private String materialName;

    /** 类型：农药/化肥/种子 */
    private String materialType;

    /** 品牌 */
    private String brand;

    /** 供应商 */
    private String supplier;

    /** 安全间隔期（天） */
    private Integer safeInterval;

    /** 创建时间 */
    private LocalDateTime createTime;
}
