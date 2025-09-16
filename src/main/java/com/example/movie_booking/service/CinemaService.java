package com.example.movie_booking.service;

import com.example.movie_booking.dto.CinemaDTO;
import com.example.movie_booking.entity.Cinema;
import com.example.movie_booking.entity.User;
import com.example.movie_booking.repository.CinemaRepository;
import com.example.movie_booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CinemaService {

    private final CinemaRepository cinemaRepository;
    private final UserRepository userRepository;

    public Cinema addCinema(CinemaDTO dto, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        Cinema cinema = new Cinema();
        cinema.setName(dto.getName());
        cinema.setLocation(dto.getLocation());
        cinema.setOwner(user);

        return cinemaRepository.save(cinema);
    }

    public Cinema updateCinema(Long id, CinemaDTO dto) {
        Cinema cinema = cinemaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy rạp"));

        cinema.setName(dto.getName());
        cinema.setLocation(dto.getLocation());

        return cinemaRepository.save(cinema);
    }

    public void deleteCinema(Long id) {
        cinemaRepository.deleteById(id);
    }

}
