package com.example.music_management_design.service;

import com.example.music_management_design.entity.Album;
import com.example.music_management_design.mapper.AlbumMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AlbumService {

    @Autowired
    private AlbumMapper albumMapper;

    public List<Album> getAllAlbums() {
        return albumMapper.findAll();
    }

    public Album getAlbumById(Long id) {
        return albumMapper.findById(id);
    }

    public void addAlbum(Album album) {
        albumMapper.insert(album);
    }

    public void updateAlbum(Album album) {
        albumMapper.update(album);
    }

    public void deleteAlbum(Long id) {
        albumMapper.delete(id);
    }
}