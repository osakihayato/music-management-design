package com.example.music_management_design.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Album {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
}