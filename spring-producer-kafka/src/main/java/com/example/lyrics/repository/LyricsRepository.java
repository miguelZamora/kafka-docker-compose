package com.example.lyrics.repository;

import com.example.lyrics.model.SongLyrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//@Repository
public interface LyricsRepository extends JpaRepository<SongLyrics, Long> {

    List<SongLyrics> findByArtistIgnoreCase(String artist);

    List<SongLyrics> findByTitleContainingIgnoreCase(String title);

    List<SongLyrics> findByGenreIgnoreCase(String genre);

    @Query("SELECT s FROM SongLyrics s WHERE LOWER(s.lyrics) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<SongLyrics> searchByLyricsKeyword(@Param("keyword") String keyword);

    Optional<SongLyrics> findByTitleIgnoreCaseAndArtistIgnoreCase(String title, String artist);

    List<SongLyrics> findTop10ByOrderByCreatedAtDesc();
}
