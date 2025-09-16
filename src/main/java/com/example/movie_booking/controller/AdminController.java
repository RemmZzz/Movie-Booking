package com.example.movie_booking.controller;

import com.example.movie_booking.entity.User;
import com.example.movie_booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    // Xem danh sách User
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Khoá tài khoản
    @PutMapping("/users/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> disableUser(@PathVariable Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));
        user.setEnabled(false);
        userRepository.save(user);
        return ResponseEntity.ok("Đã khoá tài khoản người dùng");
    }

    // Mở khoá tài khoản
    @PutMapping("/users/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> enableUser(@PathVariable Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));
        user.setEnabled(true);
        userRepository.save(user);
        return ResponseEntity.ok("Đã mở khoá tài khoản người dùng");
    }

    // Xoá tài khoản
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.badRequest().body("Người dùng không tồn tại");
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok("Đã xoá tài khoản người dùng");
    }

}
