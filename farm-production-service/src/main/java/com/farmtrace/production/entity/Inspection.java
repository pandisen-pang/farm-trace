package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 质量检测报告
 */
@Data
@TableName("t_inspection")
public class Inspection {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次ID */
    private Long batchId;

    /** 报告编号 */
    private String reportNo;

    /** 检测机构 */
    private String inspectOrg;

    /** 检测时间 */
    private LocalDateTime inspectDate;

    /** 结论：合格/不合格 */
    private String result;

    /** 检测项目（JSON） */
    private String itemJson;

    /** 报告文件地址 */
    private String reportUrl;

    /** 创建时间 */
    private LocalDateTime createTime;
}
