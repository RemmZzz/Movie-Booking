package com.example.movie_booking.request;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
