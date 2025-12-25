package com.example.musicrecommend.service.Impl;

import com.example.musicrecommend.entity.*;
import com.example.musicrecommend.dto.ProductDTO;
import com.example.musicrecommend.dto.RelateDTO;
import com.example.musicrecommend.recommend.CoreMath;
import com.example.musicrecommend.mapper.*;
import com.example.musicrecommend.service.RecommendSongListService;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Service
@RequiredArgsConstructor
public class RecommendSongListImpl implements RecommendSongListService {
    private final SongListMapper songListMapper;
    private final CollectMapper collectMapper;
    private final SongMapper songMapper;
    private final ListSongMapper listSongMapper;

    @Override
    public List<RelateDTO> getCollectData(){
        List<RelateDTO> relateDTOList = Lists.newArrayList();
        List<Collect> collectList = collectMapper.allCollect();
        for (Collect collect : collectList) {
            RelateDTO relateDTO = new RelateDTO();
            relateDTO.setUserId(collect.getUserId());
            relateDTO.setProductId(collect.getSongId());
            relateDTO.setIndex((int)(Math.random()*10+1));
            relateDTOList.add(relateDTO);
        }
        if(CollectionUtils.isEmpty(relateDTOList)){
            System.out.println("--------------------List<RelateDTO>为空！");
        }
        return relateDTOList;
    }
    @Override
    public List<ProductDTO> getSongData() {
        List<ProductDTO> productDTOList = new ArrayList<>();
        List<Song> songLists = songMapper.allSong();
        for (Song song : songLists) {
            ProductDTO productDTO = new ProductDTO();
            productDTO.setProductId(song.getId());
            productDTOList.add(productDTO);
        }
        if(CollectionUtils.isEmpty(productDTOList)){
            System.out.println("----------------------List<ProductDTO>为空！");
        }
        return productDTOList;
    }

    @Override
    public List<Song> recommendSongs(Integer userId){
        CoreMath coreMath = new CoreMath();
        List<RelateDTO> relateDTOList = getCollectData();
        List<Integer> recommendations = coreMath.recommend(userId, relateDTOList);
        List<ProductDTO> productDTOList= getSongData().stream().filter(e->recommendations.contains(e.getProductId())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(productDTOList)){
            System.out.println("-----------推荐的歌曲id集为空！");
        }
        List<Song> songList = new ArrayList<>();
        List<Integer> productIdList = productDTOList.stream().map(ProductDTO::getProductId).toList();
        for (Integer productId : productIdList) {
            songList.add(songMapper.selectByPrimaryKey(productId));
        }
        return songList;
    }

@Override
    public List<SongList> recommendSongListByCollect(Integer userId){
        List<Song> songs = recommendSongs(userId);
        if(CollectionUtils.isEmpty(songs)){
            return songListMapper.allSongList();
        }
        List<ListSong> listSongLists = listSongMapper.allListSong();
        List<Integer> songIds = songs.stream().map(Song::getId).toList();
        List<ListSong> listSongs = listSongLists.stream().filter(e -> songIds.contains(e.getSongId())).toList();
        List<SongList> songLists = new ArrayList<>();
        //获取歌单id集
        List<Integer> songListIds = listSongs.stream().map(ListSong::getSongListId).toList();
        for (Integer songListId : songListIds) {
            songLists.add(songListMapper.selectByPrimaryKey(songListId));
        }
        if(CollectionUtils.isEmpty(songLists)){
            return songListMapper.allSongList();
        }
        return songLists;
    }
}
