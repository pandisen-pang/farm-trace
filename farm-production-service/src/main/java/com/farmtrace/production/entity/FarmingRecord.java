package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 农事操作记录
 */
@Data
@TableName("t_farming_record")
public class FarmingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次ID */
    private Long batchId;

    /** 类型：播种/施肥/用药/灌溉/采收 */
    private String recordType;

    /** 操作时间 */
    private LocalDateTime operationDate;

    /** 操作人 */
    private String operator;

    /** 操作内容 */
    private String content;

    /** 使用物料 */
    private String materialName;

    /** 用量 */
    private String dosage;

    /** 创建时间 */
    private LocalDateTime createTime;
}
