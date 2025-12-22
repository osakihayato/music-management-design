package com.example.music_management_design.mapper;

import com.example.music_management_design.entity.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SongMapper {
    @Select("SELECT s.*, a.name AS album_name, CASE WHEN f.song_id IS NULL THEN FALSE ELSE TRUE END AS userIsFavorite FROM songs s LEFT JOIN albums a ON s.album_id = a.id LEFT JOIN favorites f ON s.id = f.song_id AND f.user_id = #{userId}")
    List<Song> findAllWithFavorite(@Param("userId") Long userId);

    Song findById(Long id);
    void insert(Song song);
    void update(Song song);
    void delete(Long id);
}