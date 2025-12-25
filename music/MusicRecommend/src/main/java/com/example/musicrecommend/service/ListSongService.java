package com.example.musicrecommend.service;

import com.example.musicrecommend.entity.ListSong;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
public interface ListSongService {
    boolean addListSong(ListSong listSong);

    boolean updateListSongMsg(ListSong listSong);

    boolean deleteListSong(Integer songId);

    List<ListSong> allListSong();

    List<ListSong> listSongOfSongId(Integer songListId);
}
