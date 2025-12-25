package com.example.musicrecommend.dto;

import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-18
 */
@Data
public class SingerDTO {
    private Integer id;

    private String name;

    private String pic;

    private Byte sex;

    private String birth;

    private String location;

    private String introduction;
}
