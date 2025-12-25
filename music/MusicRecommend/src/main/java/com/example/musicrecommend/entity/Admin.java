package com.example.musicrecommend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class Admin {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 管理员名称
     */
    private String name;
    /**
     * 管理员密码
     */
    private String password;
}
