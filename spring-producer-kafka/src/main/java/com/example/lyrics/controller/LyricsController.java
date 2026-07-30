package com.example.lyrics.controller;

import com.example.lyrics.model.SongLyrics;
import com.example.lyrics.service.LyricsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lyrics")
public class LyricsController {

    private final LyricsService lyricsService;

    // ✅ CONSTRUCTOR MANUAL
    public LyricsController(LyricsService lyricsService) {
        this.lyricsService = lyricsService;
    }

    @PostMapping
    public ResponseEntity<SongLyrics> createLyrics(@RequestBody SongLyrics songLyrics) {
        SongLyrics saved = lyricsService.saveLyrics(songLyrics);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<SongLyrics>> getAllLyrics() {
        return ResponseEntity.ok(lyricsService.getAllLyrics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongLyrics> getLyricsById(@PathVariable Long id) {
        return lyricsService.getLyricsById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/artist/{artist}")
    public ResponseEntity<List<SongLyrics>> getByArtist(@PathVariable String artist) {
        return ResponseEntity.ok(lyricsService.getLyricsByArtist(artist));
    }

    @GetMapping("/search/title")
    public ResponseEntity<List<SongLyrics>> searchByTitle(@RequestParam String title) {
        return ResponseEntity.ok(lyricsService.searchByTitle(title));
    }

    @GetMapping("/search/keyword")
    public ResponseEntity<List<SongLyrics>> searchByKeyword(@RequestParam String keyword) {
        return ResponseEntity.ok(lyricsService.searchByKeyword(keyword));
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<SongLyrics>> getByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(lyricsService.getLyricsByGenre(genre));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<SongLyrics>> getRecent() {
        return ResponseEntity.ok(lyricsService.getRecentLyrics());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLyrics(@PathVariable Long id) {
        lyricsService.deleteLyrics(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countLyrics() {
        return ResponseEntity.ok(lyricsService.countLyrics());
    }
}