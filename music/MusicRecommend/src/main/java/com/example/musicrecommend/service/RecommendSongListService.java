package com.example.musicrecommend.service;

import com.example.musicrecommend.dto.ProductDTO;
import com.example.musicrecommend.dto.RelateDTO;
import com.example.musicrecommend.entity.Song;
import com.example.musicrecommend.entity.SongList;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
public interface RecommendSongListService {

    List<SongList> recommendSongListByCollect(Integer userId);

    List<Song> recommendSongs(Integer userId);

    List<ProductDTO> getSongData();

    List<RelateDTO> getCollectData();
}
