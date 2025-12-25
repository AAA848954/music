package com.example.musicrecommend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-16
 */
@Data
public class AdminDTO {

    @NotNull(message = "用户名不能为空")
    private String name;

    @NotNull(message = "密码不能为空")
    private String password;
}
