package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.AdminDTO;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.AdminServiceImpl;
import jakarta.servlet.http.HttpSession;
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
@RequestMapping("/admin")
public class AdminController {
    private final AdminServiceImpl adminService;

    @PostMapping(value = "/login/status")
    public Result<String> loginStatus(AdminDTO adminDTO, HttpSession session){
        if(adminService.verityPassword(adminDTO.getName(), adminDTO.getPassword())){
            session.setAttribute("name", adminDTO.getName());
            return Result.success(1,"登录成功", adminDTO.getName());
        }
        return Result.error(0,"用户名或密码错误");
    }
}
