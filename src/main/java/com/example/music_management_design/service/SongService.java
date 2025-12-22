package com.example.music_management_design.service;

import com.example.music_management_design.entity.Song;
import com.example.music_management_design.mapper.SongMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SongService {

    @Autowired
    private SongMapper songMapper;

    public List<Song> getSongsWithFavorite(Long userId) {
        return songMapper.findAllWithFavorite(userId);
    }

    public Song getSongById(Long id) {
        return songMapper.findById(id);
    }

    public void addSong(Song song) {
        songMapper.insert(song);
    }

    public void updateSong(Song song) {
        songMapper.update(song);
    }

    public void deleteSong(Long id) {
        songMapper.delete(id);
    }
}