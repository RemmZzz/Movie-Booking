package com.example.movie_booking.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    private String description;
    private String genre;
    private String director;
    private String cast;
    private String posterUrl;

    private LocalDate releaseDate;
    private boolean isShowing;

    public void setIsShowing(boolean showing) {
        this.isShowing = showing;
    }
}
