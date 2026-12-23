package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流单
 */
@Data
@TableName("t_logistics")
public class Logistics {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物流单号 */
    private String logisticsNo;

    /** 发货企业 */
    private Long enterpriseId;

    /** 经销商ID */
    private Long dealerId;

    /** 发货时间 */
    private LocalDateTime sendDate;

    /** 签收时间 */
    private LocalDateTime receiveDate;

    /** 状态：运输中/已签收 */
    private String status;

    /** 车牌号 */
    private String carNo;

    /** 创建时间 */
    private LocalDateTime createTime;
}
