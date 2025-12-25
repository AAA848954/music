package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.CollectDTO;
import com.example.musicrecommend.entity.Collect;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.CollectServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/collection")
public class CollectController {

    private final CollectServiceImpl collectService;

    @PostMapping(value = "/add")
    public Result<Void> addCollection(CollectDTO collectDTO) {
        if (collectDTO.getSongId() == null || collectDTO.getSongId() <= 0) {
            return Result.error(0, "收藏歌曲为空");
        }
        if (collectService.existSongId(collectDTO.getUserId(), collectDTO.getSongId())) {
            return Result.error(2, "已收藏");
        }
        Collect collect = new Collect();
        collect.setUserId(collectDTO.getUserId());
        collect.setType(collectDTO.getType());
        if (collectDTO.getType() == 0) {
            collect.setSongId(collectDTO.getSongId());
        } else if (collectDTO.getType() == 1) {
            collect.setSongListId(collectDTO.getSongListId());
        }
        collect.setCreateTime(new Date());

        boolean res = collectService.addCollection(collect);
        if (res) {
            return Result.success(1, "收藏成功", null);
        } else {
            return Result.error(0, "收藏失败");
        }
    }

    //    返回的指定用户ID收藏列表
    @GetMapping(value = "/detail")
    public Result<List<Collect>> collectionOfUser(CollectDTO collectDTO) {
        Integer userId = collectDTO.getUserId();
        List<Collect> collect = collectService.collectionOfUser(userId);
        return Result.success(1, "获取成功", collect);
    }

    //    删除收藏的歌曲
    @GetMapping(value = "/delete")
    public Result<Void> deleteCollection(CollectDTO collectDTO) {
        Integer user_id = collectDTO.getUserId();
        Integer song_id = collectDTO.getSongId();
        boolean res = collectService.deleteCollect(user_id, song_id);
        if (res) {
            return Result.success(1, "删除成功", null);
        } else {
            return Result.error(0, "删除失败");
        }
    }
}