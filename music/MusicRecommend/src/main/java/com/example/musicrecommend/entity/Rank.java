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
public class Rank {
    /**
     * 主键
     */
    private Long id;
    /**
     * 歌单id
     */
    private Long songListId;
    /**
     * 用户id
     */
    private Long consumerId;
    /**
     * 分数
     */
    private Integer score;
}