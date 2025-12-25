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
public class Collect {
    /**
     * 收藏id
     */
    private Integer id;
    /**
     * 用户id
     */
    private Integer userId;
    /**
     * 类型
     */
    private Byte type;
    /**
     * 歌曲id
     */
    private Integer songId;
    /**
     * 歌单id
     */
    private Integer songListId;
    /**
     * 创建时间
     */
    private Date createTime;
}
