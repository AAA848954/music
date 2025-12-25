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
public class SongList {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 歌单标题
     */
    private String title;
    /**
     * 歌单图片
     */
    private String pic;
    /**
     * 歌单风格
     */
    private String style;
    /**
     * 歌单简介
     */
    private String introduction;

}
