package com.example.musicrecommend.dto;

import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-16
 */
@Data
public class CollectDTO {
    private Integer id;

    private Integer userId;

    private Byte type;

    private Integer songId;

    private Integer songListId;
}
