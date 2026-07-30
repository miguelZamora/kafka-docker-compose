package com.example.lyrics.service;

import com.example.lyrics.model.SongLyrics;
import com.example.lyrics.repository.LyricsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LyricsService {

    private final LyricsRepository lyricsRepository;
    private final KafkaTemplate<String, SongLyrics> kafkaTemplate;

    @Value("${kafka.topics.lyrics:lyrics-topic}")
    private String lyricsTopic;

    @Transactional
    public SongLyrics saveLyrics(SongLyrics songLyrics) {
        log.info("Guardando letras: {} - {}", songLyrics.getTitle(), songLyrics.getArtist());

        Optional<SongLyrics> existing = lyricsRepository
                .findByTitleIgnoreCaseAndArtistIgnoreCase(songLyrics.getTitle(), songLyrics.getArtist());

        if (existing.isPresent()) {
            log.warn("Ya existen letras para esta cancion. Actualizando...");
            songLyrics.setId(existing.get().getId());
        }

        SongLyrics saved = lyricsRepository.save(songLyrics);

        // Publicar en Kafka para procesamiento asincrono
        kafkaTemplate.send(lyricsTopic, saved.getId().toString(), saved);
        log.info("Mensaje enviado a Kafka topic: {}", lyricsTopic);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> getAllLyrics() {
        return lyricsRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<SongLyrics> getLyricsById(Long id) {
        return lyricsRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> getLyricsByArtist(String artist) {
        return lyricsRepository.findByArtistIgnoreCase(artist);
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> searchByTitle(String title) {
        return lyricsRepository.findByTitleContainingIgnoreCase(title);
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> searchByKeyword(String keyword) {
        return lyricsRepository.searchByLyricsKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> getLyricsByGenre(String genre) {
        return lyricsRepository.findByGenreIgnoreCase(genre);
    }

    @Transactional(readOnly = true)
    public List<SongLyrics> getRecentLyrics() {
        return lyricsRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Transactional
    public void deleteLyrics(Long id) {
        lyricsRepository.deleteById(id);
        log.info("Letras eliminadas con ID: {}", id);
    }

    @Transactional(readOnly = true)
    public long countLyrics() {
        return lyricsRepository.count();
    }
}
