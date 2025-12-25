package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.ListSongDTO;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.entity.ListSong;
import com.example.musicrecommend.service.Impl.ListSongServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/listSong")
public class ListSongController {
    private final ListSongServiceImpl listSongService;

    //    给歌单添加歌曲
    @PostMapping(value = "/add")
    public Result<Void> addListSong(ListSongDTO listSongDTO) {
        ListSong listSong = new ListSong();
        listSong.setSongId(listSongDTO.getSongId());
        listSong.setSongListId(listSongDTO.getSongListId());

        boolean res = listSongService.addListSong(listSong);
        if (res) {
            return Result.success(1, "添加成功", null);
        } else {
            return Result.error(0, "添加失败");
        }
    }

    // 返回歌单里包含的所有歌曲
    @GetMapping(value = "")
    public Result<List<ListSong>> allListSong() {
        List<ListSong> listSongs = listSongService.allListSong();
        return Result.success(1, "获取成功", listSongs);
    }

    // 返回歌单里指定歌单ID的歌曲
    @GetMapping(value = "/detail")
    public Result<List<ListSong>> listSongOfSongId(ListSongDTO listSongDTO) {
        List<ListSong> listSongs = listSongService.listSongOfSongId(listSongDTO.getSongListId());
        return Result.success(1, "获取成功", listSongs);
    }
    // 删除歌单里的歌曲
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteListSong(ListSongDTO listSongDTO) {
        boolean res = listSongService.deleteListSong(listSongDTO.getSongId());
        if (res) {
            return Result.success(1, "删除成功", null);
        } else {
            return Result.error(0, "删除失败");
        }
    }

    // 更新歌单里的歌曲信息
    @PostMapping(value = "/update")
    public Result<Boolean> updateListSongMsg(ListSongDTO listSongDTO) {
        ListSong listSong = new ListSong();

        listSong.setId(listSongDTO.getId());
        listSong.setSongId(listSongDTO.getSongId());
        listSong.setSongListId(listSongDTO.getSongListId());

        boolean res = listSongService.updateListSongMsg(listSong);
        if (res){
            return Result.success(1,"修改成功", null);
        }
        else{
            return Result.error(0,"修改失败");
        }
    }
}