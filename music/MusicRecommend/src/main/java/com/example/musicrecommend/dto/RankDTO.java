package com.example.musicrecommend.dto;

import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-18
 */
@Data
public class RankDTO {
    private Long songListId;

    private Long consumerId;

    private Integer score;
}
