package com.farmtrace.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 附件
 */
@Data
@TableName("t_attachment")
public class Attachment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型 */
    private String bizType;

    /** 业务ID */
    private Long bizId;

    /** 文件名 */
    private String fileName;

    /** 文件地址 */
    private String fileUrl;

    /** 创建时间 */
    private LocalDateTime createTime;
}
