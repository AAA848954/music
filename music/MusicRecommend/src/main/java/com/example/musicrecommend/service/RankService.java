package com.example.musicrecommend.service;

import com.example.musicrecommend.entity.Rank;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
public interface RankService {
    int rankOfSongListId(Long songListId);

    boolean addRank(Rank rank);
}
