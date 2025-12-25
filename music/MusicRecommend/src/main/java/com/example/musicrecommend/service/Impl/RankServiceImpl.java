package com.example.musicrecommend.service.Impl;

import com.example.musicrecommend.entity.Rank;
import com.example.musicrecommend.mapper.RankMapper;
import com.example.musicrecommend.service.RankService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Service
@RequiredArgsConstructor
public class RankServiceImpl implements RankService {

    private final RankMapper rankMapper;


    @Override
    public int rankOfSongListId(Long songListId) {

        int scoreSum = rankMapper.selectScoreSum(songListId);
        int rankNum = rankMapper.selectRankNum(songListId);

        if (rankNum == 0) {
            return 0;
        }

        return scoreSum / rankNum;
    }


    @Override
    public boolean addRank(Rank rank) {

        return rankMapper.insertSelective(rank) > 0;
    }
}
