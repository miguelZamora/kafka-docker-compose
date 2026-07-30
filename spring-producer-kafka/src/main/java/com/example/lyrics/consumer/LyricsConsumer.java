package com.example.lyrics.consumer;

import com.example.lyrics.model.SongLyrics;
//import com.example.lyrics.service.LyricsService;
//import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

//@Slf4j
@Component
public class LyricsConsumer {

    private static final Logger log = LoggerFactory.getLogger(LyricsConsumer.class);

    @KafkaListener(topics = "${kafka.topics.lyrics}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeLyrics(SongLyrics songLyrics) {
        log.info("========================================");
        log.info("Mensaje recibido de Kafka:");
        log.info("Cancion: {} - {}", songLyrics.getTitle(), songLyrics.getArtist());
        log.info("Album: {}", songLyrics.getAlbum());
        log.info("Genero: {}", songLyrics.getGenre());
        log.info("Anio: {}", songLyrics.getYear());
        log.info("Palabras: {}", songLyrics.getWordCount());
        log.info("Idioma: {}", songLyrics.getLanguage());
        log.info("========================================");

        // Aqui puedes agregar logica adicional:
        // - Indexar en Elasticsearch
        // - Enviar notificaciones
        // - Generar estadisticas
        // - Analisis de sentimiento
    }
}
