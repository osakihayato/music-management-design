package com.example.music_management_design.service;

import com.example.music_management_design.entity.Favorite;
import com.example.music_management_design.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    public List<Favorite> getFavoritesByUserId(Long userId) {
        return favoriteMapper.findByUserId(userId);
    }

    public void addFavorite(Long userId, Long songId) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setSongId(songId);
        favoriteMapper.insert(favorite);
    }

    public void removeFavorite(Long userId, Long songId) {
        favoriteMapper.delete(userId, songId);
    }
}