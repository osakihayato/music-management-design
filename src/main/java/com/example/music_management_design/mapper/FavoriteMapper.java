package com.example.music_management_design.mapper;

import com.example.music_management_design.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    List<Favorite> findByUserId(@Param("userId") Long userId);
    void insert(Favorite favorite);
    void delete(@Param("userId") Long userId, @Param("songId") Long songId);
}