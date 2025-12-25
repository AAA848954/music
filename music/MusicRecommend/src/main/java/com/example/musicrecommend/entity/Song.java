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
public class Song {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 歌手id
     */
    private Integer singerId;
    /**
     * 歌曲名
     */
    private String name;
    /**
     * 歌曲简介
     */
    private String introduction;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 歌曲图片
     */
    private String pic;
    /**
     * 歌词
     */
    private String lyric;
    /**
     * 歌曲地址
     */
    private String url;
}
