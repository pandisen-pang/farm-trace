package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 企业主体
 */
@Data
@TableName("t_enterprise")
public class Enterprise {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 企业编码 */
    private String entCode;

    /** 企业名称 */
    private String entName;

    /** 类型：种植/加工/流通 */
    private String entType;

    /** 法人 */
    private String legalPerson;

    /** 联系电话 */
    private String phone;

    /** 地址 */
    private String address;

    /** 营业执照号 */
    private String licenseNo;

    /** 创建时间 */
    private LocalDateTime createTime;
}
