package com.example.musicrecommend.dto;

import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-18
 */
@Data
public class SongDTO {
    private Integer id;

    private Integer singerId;

    private String name;

    private String introduction;

    private String pic;

    private String lyric;

    private String url;
}
