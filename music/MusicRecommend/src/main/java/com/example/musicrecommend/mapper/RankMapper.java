package com.example.musicrecommend.mapper;

import com.example.musicrecommend.entity.Rank;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Mapper
public interface RankMapper {
    int insert(Rank record);

    int insertSelective(Rank record);

    int selectScoreSum(Long songListId);

    int selectRankNum(Long songListId);

    List<Rank> selectRanks();
}
