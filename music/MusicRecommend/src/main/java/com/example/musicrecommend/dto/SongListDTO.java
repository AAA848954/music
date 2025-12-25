package com.example.musicrecommend.dto;

import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-18
 */
@Data
public class SongListDTO {

    private Integer id;

    private String title;

    private String pic;

    private String style;

    private String introduction;
}
