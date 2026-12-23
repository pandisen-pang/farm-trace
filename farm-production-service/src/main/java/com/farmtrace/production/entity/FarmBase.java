package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 种植/养殖基地
 */
@Data
@TableName("t_base")
public class FarmBase {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 基地编码 */
    private String baseCode;

    /** 基地名称 */
    private String baseName;

    /** 负责人ID */
    private Long farmerId;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** 县 */
    private String county;

    /** 详细地址 */
    private String address;

    /** 面积（亩） */
    private BigDecimal area;

    /** 土壤类型 */
    private String soilType;

    /** 经度 */
    private String lng;

    /** 纬度 */
    private String lat;

    /** 创建时间 */
    private LocalDateTime createTime;
}
