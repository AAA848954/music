package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.RankDTO;
import com.example.musicrecommend.entity.Rank;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.RankServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/rank")
public class RankController {
    private final RankServiceImpl rankService;

    @PostMapping(value = "/add")
    public Result<Void> addRank(RankDTO rankDTO){
        Rank rank = new Rank();
        rank.setSongListId(rankDTO.getSongListId());
        rank.setConsumerId(rankDTO.getConsumerId());
        rank.setScore(rankDTO.getScore());

        boolean res = rankService.addRank(rank);
        if (res){
            return Result.success(1, "评价成功", null);
        }else {
            return Result.error(0, "评价失败");
        }
    }

    //    获取指定歌单的评分
    @GetMapping(value = "")
    public Result<Integer> rankOfSongListId(RankDTO rankDTO){
        Long songListId = rankDTO.getSongListId();
        int rank = rankService.rankOfSongListId(songListId);
        return Result.success(1, "获取成功", rank);
    }
}

