package com.example.musicrecommend.service.Impl;

import com.example.musicrecommend.entity.Song;
import com.example.musicrecommend.mapper.SongMapper;
import com.example.musicrecommend.service.SongService;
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
public class SongServiceImpl implements SongService {

    private final SongMapper songMapper;

    @Override
    public List<Song> allSong() {
        return songMapper.allSong();
    }

    @Override
    public boolean addSong(Song song) {
        return songMapper.insertSelective(song) > 0;
    }

    @Override
    public boolean updateSongMsg(Song song) {
        return songMapper.updateSongMsg(song) > 0;
    }

    @Override
    public boolean updateSongUrl(Song song) {
        return songMapper.updateSongUrl(song) > 0;
    }

    @Override
    public boolean updateSongPic(Song song) {
        return songMapper.updateSongPic(song) > 0;
    }

    @Override
    public boolean deleteSong(Integer id) {
        return songMapper.deleteSong(id) > 0;
    }

    @Override
    public List<Song> songOfSingerId(Integer singerId) {
        return songMapper.songOfSingerId(singerId);
    }

    @Override
    public List<Song> songOfId(Integer id) {
        return songMapper.songOfId(id);
    }

    @Override
    public List<Song> songOfSingerName(String name) {
        return songMapper.songOfSingerName(name);
    }

    @Override
    public List<Song> songOfName(String name) {
        return songMapper.songOfName(name);
    }
}
