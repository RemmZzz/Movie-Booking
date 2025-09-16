package com.example.movie_booking.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "cinemas")
public class Cinema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String address;
    private boolean active;
    private String city;
    private String location;

    @ManyToOne
    private User owner;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
