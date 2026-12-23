package com.farmtrace.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据字典
 */
@Data
@TableName("t_dict")
public class Dict {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 字典类型，如 record_type / batch_status */
    private String dictType;

    /** 字典编码（存库值） */
    private String dictCode;

    /** 显示名称 */
    private String dictLabel;

    /** 排序号 */
    private Integer sortNo;

    /** 状态 1启用 0停用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
