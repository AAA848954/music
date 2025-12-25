package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.ConsumerDTO;
import com.example.musicrecommend.entity.Consumer;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.ConsumerServiceImpl;
import jakarta.servlet.http.HttpSession;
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
@RequestMapping("/user")
public class ConsumerController {
    private final ConsumerServiceImpl consumerService;

    @Configuration
    public static class MyPicConfig implements WebMvcConfigurer {
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
            registry.addResourceHandler("/avatorImages/**").addResourceLocations("file:D:\\MusicRecommend\\avatorImages\\");
            registry.addResourceHandler("/img/**").addResourceLocations("file:D:\\MusicRecommend\\img\\");
        }
    }

    @PostMapping(value = "/add")
    public Result<Void> addUser(ConsumerDTO consumerDTO){
        if(consumerDTO.getUsername() == null){
            return Result.error(0, "用户名或密码错误");
        }
        Consumer consumer = new Consumer();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date myBirth;
        try {
            myBirth = dateFormat.parse(consumerDTO.getBirth());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        consumer.setUsername(consumerDTO.getUsername());
        consumer.setPassword(consumerDTO.getPassword());
        consumer.setSex(consumerDTO.getSex());
        if (consumerDTO.getPhoneNum() == null) {
            consumer.setPhoneNum(null);
        } else{
            consumer.setPhoneNum(consumerDTO.getPhoneNum());
        }
        if (consumerDTO.getEmail() == null) {
            consumer.setEmail(null);
        } else{
            consumer.setEmail(consumerDTO.getEmail());
        }
        consumer.setBirth(myBirth);
        consumer.setIntroduction(consumerDTO.getIntroduction());
        consumer.setLocation(consumerDTO.getLocation());
        consumer.setAvator(consumerDTO.getAvator());
        consumer.setCreateTime(new Date());
        consumer.setUpdateTime(new Date());

        boolean res = consumerService.addUser(consumer);
        if (res) {
            return Result.success(1, "注册成功", null);
        }
        else{
            return Result.error(0, "注册失败");
        }
    }

    //    判断是否登录成功
    @PostMapping(value = "/login/status")
    public Result<List<Consumer>> loginStatus(ConsumerDTO consumerDTO, HttpSession session){
        boolean res = consumerService.verityPasswd(consumerDTO.getUsername(), consumerDTO.getPassword());
        if (res){
            session.setAttribute("username", consumerDTO.getUsername());
            List<Consumer> consumer = consumerService.loginStatus(consumerDTO.getUsername());
            return Result.success(1, "登录成功", consumer);
        }else{
            return Result.error(0, "用户名或密码错误");
        }
    }

    //    返回所有用户
    @GetMapping(value = "")
    public Result<List<Consumer>> allUser(){
        List<Consumer> consumers = consumerService.allUser();
        return Result.success(1, "获取成功", consumers);
    }

    //    返回指定ID的用户
    @GetMapping(value = "/detail")
    public Result<List<Consumer>> userOfId(ConsumerDTO consumerDTO){
        Integer id = consumerDTO.getId();
        return Result.success(1, "获取成功", consumerService.userOfId(id));
    }

    //    删除用户
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteUser(ConsumerDTO consumerDTO){
        Integer id = consumerDTO.getId();
        return Result.success(1, "删除成功", consumerService.deleteUser(id));
    }

    //    更新用户信息
    @PostMapping(value = "/update")
    public Result<Void> updateUserMsg(ConsumerDTO consumerDTO){
        Consumer consumer = new Consumer();
        if(consumerDTO.getUsername() == null){
            return Result.error(0,"用户名不能为空");
        }
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date myBirth;
        try {
            myBirth = dateFormat.parse(consumerDTO.getBirth());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        consumer.setId(consumerDTO.getId());
        consumer.setUsername(consumerDTO.getUsername());
        consumer.setPassword(consumerDTO.getPassword());
        consumer.setSex(consumerDTO.getSex());
        consumer.setPhoneNum(consumerDTO.getPhoneNum());
        consumer.setEmail(consumerDTO.getEmail());
        consumer.setBirth(myBirth);
        consumer.setIntroduction(consumerDTO.getIntroduction());
        consumer.setLocation(consumerDTO.getLocation());
        consumer.setUpdateTime(new Date());
        boolean res = consumerService.updateUserMsg(consumer);
        if (res){
            return Result.success(1, "修改成功", null);
        }else{
            return Result.error(0, "修改失败");
        }
    }

    @PostMapping(value = "/avatar/update")
    public Result<String> updateUserPic(@RequestParam("file") MultipartFile avatorFile,@RequestParam("id") int id){
        if(avatorFile.isEmpty()){
            return Result.error(0,"文件上传失败！");
        }

        String fileName = System.currentTimeMillis()+avatorFile.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() + "avatorImages" ;
        File file1 = new File(filePath);
        if (!file1.exists()) {
            if (!file1.mkdirs()) {
                log.error("无法创建目录: {}", file1.getAbsolutePath());
                return Result.error(0, "文件目录创建失败");
            }
        }
        File dest = new File(filePath + FileSystems.getDefault().getSeparator() + fileName);
        String storeAvatorPath = "/avatorImages/"+fileName;
        try {
            avatorFile.transferTo(dest);
            Consumer consumer = new Consumer();
            consumer.setId(id);
            consumer.setAvator(storeAvatorPath);
            boolean res = consumerService.updateUserAvator(consumer);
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
