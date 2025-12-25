package com.example.musicrecommend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consumer {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 用户名
     */
    private String username;
    /**
     * 密码
     */
    private String password;
    /**
     * 性别
     */
    private Byte sex;
    /**
     * 手机号
     */
    private String phoneNum;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 生日
     */
    private Date birth;
    /**
     * 个性签名
     */
    private String introduction;
    /**
     * 地址
     */
    private String location;
    /**
     * 头像
     */
    private String avator;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
}
