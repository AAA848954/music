package com.example.musicrecommend.service.Impl;

import com.example.musicrecommend.mapper.AdminMapper;
import com.example.musicrecommend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;

    @Override
    public boolean verityPassword(String name, String password) {
        return adminMapper.verifyPassword(name, password) > 0;
    }
}
