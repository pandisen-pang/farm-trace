package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流节点
 */
@Data
@TableName("t_logistics_node")
public class LogisticsNode {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物流单ID */
    private Long logisticsId;

    /** 节点时间 */
    private LocalDateTime nodeTime;

    /** 类型：出库/中转/到达 */
    private String nodeType;

    /** 地点 */
    private String location;

    /** 操作人 */
    private String operator;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
