package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.SongDTO;
import com.example.musicrecommend.entity.Song;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.SongServiceImpl;
import jakarta.servlet.MultipartConfigElement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.util.unit.DataUnit;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.Date;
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
@RequestMapping("/song")
public class SongController {
    private final SongServiceImpl songService;


    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        //文件最大10M,DataUnit提供5中类型B,KB,MB,GB,TB
        factory.setMaxFileSize(DataSize.of(10, DataUnit.MEGABYTES));
        // 设置总上传数据总大小10M
        factory.setMaxRequestSize(DataSize.of(10, DataUnit.MEGABYTES));
        return factory.createMultipartConfig();
    }

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/songPic/**").addResourceLocations("file:D:\\MusicRecommend\\img\\songPic\\");
            registry.addResourceHandler("/song/**").addResourceLocations("file:D:\\MusicRecommend\\song\\");
        }
    }

    //    添加歌曲
    @PostMapping(value = "/add")
    public Result<String> addSong(SongDTO songDTO, @RequestParam("file") MultipartFile mpfile){
        String pic = "/img/songPic/tubiao.jpg";

        if (mpfile.isEmpty()) {
            return Result.error(0, "上传失败");
        }
        String fileName = mpfile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "song";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }

        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeUrlPath = "/song/"+fileName;
        try {
            mpfile.transferTo(dest);
            Song song = new Song();
            song.setSingerId(songDTO.getSingerId());
            song.setName(songDTO.getName());
            song.setIntroduction(songDTO.getIntroduction());
            song.setCreateTime(new Date());
            song.setUpdateTime(new Date());
            song.setPic(pic);
            song.setLyric(songDTO.getLyric());
            song.setUrl(storeUrlPath);
            boolean res = songService.addSong(song);
            if (res) {
                return Result.success(1, "上传成功", storeUrlPath);
            } else {
                return Result.error(0, "上传失败");
            }
        }catch (IOException e){
            log.error("头像上传失败: {}", e.getMessage());
            return Result.error(0, "文件处理异常: " + e.getLocalizedMessage());
        }
    }

    //    返回所有歌曲
    @GetMapping(value = "")
    public Result<List<Song>> allSong(){
        List<Song> songs = songService.allSong();
        return Result.success(1, "获取成功", songs);
    }

    //    返回指定歌曲ID的歌曲
    @GetMapping(value = "/detail")
    public Result<List<Song>> songOfId(SongDTO songDTO){
        List<Song> songs = songService.songOfId(songDTO.getId());
        return Result.success(1, "获取成功", songs);
    }

    //    返回指定歌手ID的歌曲
    @GetMapping(value = "/singer/detail")
    public Result<List<Song>> songOfSingerId(SongDTO songDTO){
        List<Song> songs = songService.songOfSingerId(songDTO.getSingerId());
        return Result.success(1, "获取成功", songs);
    }

    //    返回指定歌手名的歌曲
    @GetMapping(value = "/singerName/detail")
    public Result<List<Song>> songOfSingerName(SongDTO songDTO){
        List<Song> songs = songService.songOfSingerName('%' + songDTO.getName() + '%');
        return Result.success(1, "获取成功", songs);
    }

    //    返回指定歌曲名的歌曲
    @GetMapping(value = "/name/detail")
    public Result<List<Song>> songOfName(SongDTO songDTO){
        List<Song> songs = songService.songOfName(songDTO.getName());
        return Result.success(1, "获取成功", songs);
    }

    //    删除歌曲
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteSong(SongDTO songDTO){
        return Result.success(1, "删除成功", songService.deleteSong(songDTO.getId()));
    }

    //    更新歌曲信息
    @PostMapping(value = "/update")
    public Result<Void> updateSongMsg(SongDTO songDTO){

        Song song = new Song();
        song.setId(songDTO.getId());
        song.setSingerId(songDTO.getSingerId());
        song.setName(songDTO.getName());
        song.setIntroduction(songDTO.getIntroduction());
        song.setUpdateTime(new Date());
        song.setLyric(songDTO.getLyric());

        boolean res = songService.updateSongMsg(song);
        if (res){
            return Result.success(1, "修改成功", null);
        }else {
            return Result.error(0, "修改失败");
        }
    }

    //    更新歌曲图片
    @PostMapping(value = "/img/update")
    public Result<String> updateSongPic(@RequestParam("file") MultipartFile urlFile, @RequestParam("id")int id){

        if (urlFile.isEmpty()) {
            return Result.error(0, "上传失败");
        }

        String fileName = System.currentTimeMillis()+urlFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "img" + FileSystems.getDefault().getSeparator() + "songPic";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }

        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeUrlPath = "/img/songPic/"+fileName;
        try {
            urlFile.transferTo(dest);
            Song song = new Song();
            song.setId(id);
            song.setPic(storeUrlPath);
            boolean res = songService.updateSongPic(song);
            if (res){
                return Result.success(1, "上传成功", storeUrlPath);
            }else {
                return Result.error(0, "上传失败");
            }
        }catch (IOException e){
            log.error("头像上传失败: {}", e.getMessage());
            return Result.error(0, "文件处理异常: " + e.getLocalizedMessage());
        }
    }

    //    更新歌曲URL
    @PostMapping(value = "/url/update")
    public Result<String> updateSongUrl(@RequestParam("file") MultipartFile urlFile, @RequestParam("id")int id){

        if (urlFile.isEmpty()) {
            return Result.error(0, "上传失败");
        }
        String fileName = urlFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "song";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }

        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeUrlPath = "/song/"+fileName;
        try {
            urlFile.transferTo(dest);
            Song song = new Song();
            song.setId(id);
            song.setUrl(storeUrlPath);
            boolean res = songService.updateSongUrl(song);
            if (res){
                return Result.success(1, "上传成功", storeUrlPath);
            }else {
                return Result.error(0, "上传失败");
            }
        }catch (IOException e){
            log.error("头像上传失败: {}", e.getMessage());
            return Result.error(0, "文件处理异常: " + e.getLocalizedMessage());
        }
    }
}
