package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.SongListDTO;
import com.example.musicrecommend.entity.SongList;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.RecommendSongListImpl;
import com.example.musicrecommend.service.Impl.SongListServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/songList")
public class SongListController {

    private final SongListServiceImpl songListService;
    private final RecommendSongListImpl recommendSongListService;

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/songListPic/**").addResourceLocations("file:D:\\MusicRecommend\\img\\songListPic\\");
        }
    }

    @PostMapping(value = "/add")
    public Result<Void> addSongList(SongListDTO songListDTO){

        SongList songList = new SongList();
        songList.setTitle(songListDTO.getTitle());
        songList.setPic(songListDTO.getPic());
        songList.setIntroduction(songListDTO.getIntroduction());
        songList.setStyle(songListDTO.getStyle());

        boolean res = songListService.addSongList(songList);
        if (res){
            return Result.success(1, "添加成功", null);
        } else {
            return Result.error(0, "添加失败");
        }
    }
    @GetMapping(value = "")
    public Result<List<SongList>> allSongList(){
        List<SongList> songList = songListService.allSongList();
        return Result.success(1, "获取成功", songList);
    }

    @GetMapping(value = "/recommend")
    public Result<List<SongList>> recommendSongList(@RequestParam(value = "userId",defaultValue = " ") String userId){
        if(StringUtils.isBlank(userId)||"null".equals(userId)) {
            return Result.success(1, "获取成功", songListService.allSongList());
        }else{
            return Result.success(1, "获取成功", recommendSongListService.recommendSongListByCollect(Integer.parseInt(userId)));
        }
    }
    @GetMapping(value = "/title/detail")
    public Result<List<SongList>> songListOfTitle(SongListDTO songListDTO){
        return Result.success(1, "获取成功", songListService.songListOfTitle(songListDTO.getTitle()));
    }
    @GetMapping(value = "/likeTitle/detail")
    public Result<List<SongList>> songListOfLikeTitle(SongListDTO songListDTO){
        return Result.success(1, "获取成功", songListService.likeTitle('%'+ songListDTO.getTitle() + '%'));
    }
    @GetMapping(value = "/style/detail")
    public Result<List<SongList>> songListOfStyle(SongListDTO songListDTO){
        return Result.success(1, "获取成功", songListService.likeStyle('%'+ songListDTO.getStyle() + '%'));
    }
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteSongList(SongListDTO songListDTO){
        return Result.success(1, "删除成功",songListService.deleteSongList(songListDTO.getId()));
    }
    @PostMapping(value = "/update")
    public Result<Void> updateSongListMsg(SongListDTO songListDTO){

        SongList songList = new SongList();
        songList.setId(songListDTO.getId());
        songList.setTitle(songListDTO.getTitle());
        songList.setPic(songListDTO.getPic());
        songList.setIntroduction(songListDTO.getIntroduction());
        songList.setStyle(songListDTO.getStyle());

        boolean res = songListService.updateSongListMsg(songList);
        if (res){
            return Result.success(1, "修改成功", null);
        }else {
            return Result.error(0, "修改失败");
        }
    }
    @PostMapping(value = "/img/update")
    public Result<String> updateSongListPic(@RequestParam("file") MultipartFile avatorFile, @RequestParam("id")int id){

        if (avatorFile.isEmpty()) {
            return Result.error(0, "文件上传失败！");
        }
        String fileName = System.currentTimeMillis()+avatorFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "img" + FileSystems.getDefault().getSeparator() + "songListPic" ;
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }

        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeAvatorPath = "/img/songListPic/"+fileName;
        try {
            avatorFile.transferTo(dest);
            SongList songList = new SongList();
            songList.setId(id);
            songList.setPic(storeAvatorPath);
            boolean res = songListService.updateSongListImg(songList);
            if (res){
                return Result.success(1, "上传成功", storeAvatorPath);
            }else {
                return Result.error(0, "上传失败");
            }
        }catch (IOException e){
            log.error("头像上传失败: {}", e.getMessage());
            return Result.error(0, "文件处理异常: " + e.getLocalizedMessage());
        }
    }
}
