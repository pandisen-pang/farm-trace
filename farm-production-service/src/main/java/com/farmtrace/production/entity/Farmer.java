package com.farmtrace.production.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 农户/生产者
 */
@Data
@TableName("t_farmer")
public class Farmer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 农户编码 */
    private String farmerCode;

    /** 农户姓名 */
    private String farmerName;

    /** 联系电话 */
    private String phone;

    /** 身份证号 */
    private String idCard;

    /** 住址 */
    private String address;

    /** 信用等级 */
    private String creditLevel;

    /** 创建时间 */
    private LocalDateTime createTime;
}
