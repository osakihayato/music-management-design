package com.example.music_management_design.controller;

import com.example.music_management_design.entity.Song;
import com.example.music_management_design.service.SongService;
import com.example.music_management_design.service.FavoriteService;
import com.example.music_management_design.service.AlbumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class SongController {

    @Autowired
    private SongService songService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private AlbumService albumService;

    private final Long currentUserId = 1L; // 簡易的に固定

    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("songs", songService.getSongsWithFavorite(currentUserId));
        return "songs/list";
    }

    @GetMapping("/songs/add")
    public String addForm(Model model) {
        model.addAttribute("song", new Song());
        model.addAttribute("albums", albumService.getAllAlbums());
        return "songs/add";
    }

    @PostMapping("/songs")
    public String add(@ModelAttribute Song song) {
        songService.addSong(song);
        return "redirect:/";
    }

    @GetMapping("/songs/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("song", songService.getSongById(id));
        model.addAttribute("albums", albumService.getAllAlbums());
        return "songs/edit";
    }

    @PostMapping("/songs/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Song song) {
        song.setId(id);
        songService.updateSong(song);
        return "redirect:/";
    }

    @PostMapping("/songs/delete/{id}")
    public String delete(@PathVariable Long id) {
        songService.deleteSong(id);
        return "redirect:/";
    }

    @PostMapping("/favorites/toggle/{songId}")
    public String toggleFavorite(@PathVariable Long songId) {
        // 現在の状態を確認してトグル
        Song song = songService.getSongById(songId);
        if (song.getUserIsFavorite()) {
            favoriteService.removeFavorite(currentUserId, songId);
        } else {
            favoriteService.addFavorite(currentUserId, songId);
        }
        return "redirect:/";
    }
}