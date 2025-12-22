package com.example.music_management_design.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Song {
    private Long id;
    private String name;
    private String artistName;
    private Long albumId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // ユーザー別お気に入り表示用
    private Boolean userIsFavorite;
    // アルバム名表示用
    private String albumName;
}