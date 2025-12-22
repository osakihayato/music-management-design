package com.example.music_management_design.mapper;

import com.example.music_management_design.entity.Album;

import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AlbumMapper {
    @Select("SELECT * FROM albums")
    List<Album> findAll();

    @Select("SELECT * FROM albums WHERE id = #{id}")
    Album findById(Long id);

    @Insert("INSERT INTO albums (name, artist, release_date) VALUES (#{name}, #{artist}, #{releaseDate})")
    void insert(Album album);

    @Update("UPDATE albums SET name = #{name}, artist = #{artist}, release_date = #{releaseDate} WHERE id = #{id}")
    void update(Album album);

    @Delete("DELETE FROM albums WHERE id = #{id}")
    void delete(Long id);
}