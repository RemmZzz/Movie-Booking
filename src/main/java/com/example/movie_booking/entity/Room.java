package com.example.movie_booking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private int totalSeats;

    @ManyToOne
    @JoinColumn(name = "cinema_id")
    private Cinema cinema;

}
