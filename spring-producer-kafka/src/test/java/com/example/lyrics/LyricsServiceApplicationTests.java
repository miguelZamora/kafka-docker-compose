package com.example.lyrics;

import com.example.lyrics.model.SongLyrics;
import com.example.lyrics.repository.LyricsRepository;
import com.example.lyrics.service.LyricsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class LyricsServiceApplicationTests {

    @Autowired
    private LyricsService lyricsService;

    @MockBean
    private LyricsRepository lyricsRepository;

    @MockBean
    private KafkaTemplate<String, SongLyrics> kafkaTemplate;

    @Test
    void contextLoads() {
        assertNotNull(lyricsService);
    }

    @Test
    void testSaveLyrics() {
        SongLyrics lyrics = SongLyrics.builder()
                .title("Bohemian Rhapsody")
                .artist("Queen")
                .album("A Night at the Opera")
                .lyrics("Is this the real life? Is this just fantasy?")
                .genre("Rock")
                .year(1975)
                .language("English")
                .build();

        SongLyrics saved = SongLyrics.builder()
                .id(1L)
                .title("Bohemian Rhapsody")
                .artist("Queen")
                .album("A Night at the Opera")
                .lyrics("Is this the real life? Is this just fantasy?")
                .genre("Rock")
                .year(1975)
                .language("English")
                .wordCount(9)
                .build();

        when(lyricsRepository.save(any(SongLyrics.class))).thenReturn(saved);
        when(kafkaTemplate.send(anyString(), anyString(), any(SongLyrics.class))).thenReturn(null);

        SongLyrics result = lyricsService.saveLyrics(lyrics);

        assertNotNull(result);
        assertEquals("Bohemian Rhapsody", result.getTitle());
        assertEquals("Queen", result.getArtist());
        assertEquals(9, result.getWordCount());
        verify(lyricsRepository, times(1)).save(any(SongLyrics.class));
    }
}
