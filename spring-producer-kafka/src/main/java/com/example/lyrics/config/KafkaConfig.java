package com.example.lyrics.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.lyrics}")
    private String lyricsTopic;

    @Value("${kafka.topics.lyrics-processed}")
    private String lyricsProcessedTopic;

    @Bean
    public NewTopic lyricsTopic() {
        return TopicBuilder.name(lyricsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic lyricsProcessedTopic() {
        return TopicBuilder.name(lyricsProcessedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
