package com.example.music_management_design.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long userId;
    private Long songId;
    private LocalDateTime createdAt;
}