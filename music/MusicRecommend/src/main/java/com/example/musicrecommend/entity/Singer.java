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
public class Singer {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 歌手名称
     */
    private String name;
    /**
     * 性别 1:男  0:女
     */
    private Byte sex;
    /**
     * 歌手图片
     */
    private String pic;
    /**
     * 歌手生日
     */
    private Date birth;
    /**
     * 歌手地区
     */
    private String location;
    /**
     * 歌手简介
     */
    private String introduction;
}
