package com.farmtrace.circulation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 经销商
 */
@Data
@TableName("t_dealer")
public class Dealer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 经销商编码 */
    private String dealerCode;

    /** 名称 */
    private String dealerName;

    /** 联系人 */
    private String contact;

    /** 电话 */
    private String phone;

    /** 地址 */
    private String address;

    /** 创建时间 */
    private LocalDateTime createTime;
}
