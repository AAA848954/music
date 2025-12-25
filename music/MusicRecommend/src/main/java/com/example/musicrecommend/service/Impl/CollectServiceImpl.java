package com.example.musicrecommend.service.Impl;

import com.example.musicrecommend.entity.Collect;
import com.example.musicrecommend.mapper.CollectMapper;
import com.example.musicrecommend.service.CollectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements CollectService {
    private final CollectMapper collectMapper;

    @Override
    public boolean addCollection(Collect collect){
        return collectMapper.insertSelective(collect) > 0;
    }

    @Override
    public boolean existSongId(Integer userId, Integer songId) {
        return collectMapper.existSongId(userId, songId) > 0;
    }

    @Override
    public boolean deleteCollect(Integer userId, Integer songId) {
        return collectMapper.deleteCollect(userId, songId) > 0;
    }

    @Override
    public List<Collect> collectionOfUser(Integer userId){
        return collectMapper.collectionOfUser(userId);
    }
}
