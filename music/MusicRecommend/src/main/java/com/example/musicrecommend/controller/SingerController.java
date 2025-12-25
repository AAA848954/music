package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.SingerDTO;
import com.example.musicrecommend.entity.Singer;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.SingerServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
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
@RequestMapping("/singer")
public class SingerController {
    private final SingerServiceImpl singerService;


    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/img/singerPic/**").addResourceLocations("file:D:\\MusicRecommend\\img\\singerPic\\");
        }
    }

    //    添加歌手
    @PostMapping(value = "/add")
    public Result<Void> addSinger(SingerDTO singerDTO){
        Singer singer = new Singer();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date myBirth;
        try {
            myBirth = dateFormat.parse(singerDTO.getBirth());
        }catch (ParseException e){
            throw new RuntimeException(e);
        }
        singer.setName(singerDTO.getName());
        singer.setSex(singerDTO.getSex());
        singer.setPic(singerDTO.getPic());
        singer.setBirth(myBirth);
        singer.setLocation(singerDTO.getLocation());
        singer.setIntroduction(singerDTO.getIntroduction());

        boolean res = singerService.addSinger(singer);
        if (res){
            return Result.success(1, "添加成功", null);
        }else {
            return Result.error(0, "添加失败");
        }
    }

    //    返回所有歌手
    @GetMapping(value = "")
    public Result<List<Singer>> allSinger(){
        List<Singer> singers = singerService.allSinger();
        return Result.success(1, "获取成功", singers);
    }

    //    根据歌手名查找歌手
    @GetMapping(value = "/name/detail")
    public Result<List<Singer>> singerOfName(SingerDTO singerDTO){
        List<Singer> singers = singerService.singerOfName(singerDTO.getName());
        return Result.success(1, "获取成功", singers);
    }

    //    根据歌手性别查找歌手
    @GetMapping(value = "/sex/detail")
    public Result<List<Singer>> singerOfSex(SingerDTO singerDTO){
        List<Singer> singers = singerService.singerOfSex(Integer.valueOf(singerDTO.getSex()));
        return Result.success(1, "获取成功", singers);
    }

    //    删除歌手
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteSinger(SingerDTO singerDTO){
        return Result.success(1, "删除成功", singerService.deleteSinger(singerDTO.getId()));
    }

    //    更新歌手信息
    @PostMapping(value = "/update")
    public Result<Void> updateSingerMsg(SingerDTO singerDTO){
        Singer singer = new Singer();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date myBirth;
        try {
            myBirth = dateFormat.parse(singerDTO.getBirth());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        singer.setId(singerDTO.getId());
        singer.setName(singerDTO.getName());
        singer.setSex(singerDTO.getSex());
        singer.setPic(singerDTO.getPic());
        singer.setBirth(myBirth);
        singer.setLocation(singerDTO.getLocation());
        singer.setIntroduction(singerDTO.getIntroduction());

        boolean res = singerService.updateSingerMsg(singer);
        if (res){
            return Result.success(1, "修改成功", null);
        } else {
            return Result.error(0, "修改失败");
        }
    }

    //    更新歌手头像
    @PostMapping(value = "/avatar/update")
    public Result<String> updateSingerPic(@RequestParam("file") MultipartFile avatorFile, @RequestParam("id")int id){
        if (avatorFile.isEmpty()) {
            return Result.error(0, "文件上传失败！");
        }

        String fileName = System.currentTimeMillis()+avatorFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "img" + FileSystems.getDefault().getSeparator() + "singerPic" ;
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }

        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeAvatorPath = "/img/singerPic/"+fileName;
        try {
            avatorFile.transferTo(dest);
            Singer singer = new Singer();
            singer.setId(id);
            singer.setPic(storeAvatorPath);
            boolean res = singerService.updateSingerPic(singer);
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
