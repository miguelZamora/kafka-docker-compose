package com.example.lyrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LyricsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(LyricsServiceApplication.class, args);
    }
}
