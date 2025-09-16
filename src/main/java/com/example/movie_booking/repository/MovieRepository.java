package com.example.movie_booking.repository;

import com.example.movie_booking.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByTitleContainingIgnoreCase(String keyword);
    List<Movie> findByGenre(String genre);
    List<Movie> findByReleaseDate(LocalDate date);
    List<Movie> findByIsShowing(Boolean isShowing);
}
