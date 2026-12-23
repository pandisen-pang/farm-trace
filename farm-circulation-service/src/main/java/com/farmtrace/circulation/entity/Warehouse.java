package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 仓库
 */
@Data
@TableName("t_warehouse")
public class Warehouse {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 所属企业 */
    private Long enterpriseId;

    /** 地址 */
    private String address;

    /** 创建时间 */
    private LocalDateTime createTime;
}
