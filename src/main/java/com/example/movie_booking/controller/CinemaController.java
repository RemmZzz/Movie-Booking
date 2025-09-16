package com.example.movie_booking.controller;

import com.example.movie_booking.dto.CinemaDTO;
import com.example.movie_booking.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATER_OWNER')")
    public ResponseEntity<?> addCinema(@RequestBody CinemaDTO dto, Authentication authentication) {
        return ResponseEntity.ok(cinemaService.addCinema(dto, authentication));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATER_OWNER')")
    public ResponseEntity<?> updateCinema(@PathVariable Long id, @RequestBody CinemaDTO dto) {
        return ResponseEntity.ok(cinemaService.updateCinema(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATER_OWNER')")
    public ResponseEntity<?> deleteCinema(@PathVariable Long id) {
        cinemaService.deleteCinema(id);
        return ResponseEntity.ok("Xoá thành công");
    }

}
