package com.example.movie_booking.service;

import com.example.movie_booking.request.*;
import com.example.movie_booking.dto.UpdateProfileRequest;
import com.example.movie_booking.dto.UserDTO;
import com.example.movie_booking.entity.PasswordResetToken;
import com.example.movie_booking.entity.User;
import com.example.movie_booking.entity.VerificationToken;
import com.example.movie_booking.enums.Role;
import com.example.movie_booking.repository.PasswordResetTokenRepository;
import com.example.movie_booking.repository.UserRepository;

import com.example.movie_booking.repository.VerificationTokenRepository;
import com.example.movie_booking.response.AuthResponse;
import com.example.movie_booking.security.JwtUtlis;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtUtlis jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final VerificationTokenRepository verificationTokenRepository;

    //    Dang ky
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã được sử dụng");
        }

        // 1. Tạo user mới
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : Role.USER);
        user.setEmailVerified(false);

        // 2. Lưu user
        userRepository.save(user);

        // 3. Tạo token xác minh
        String token = UUID.randomUUID().toString();

        VerificationToken verificationToken = new VerificationToken();
        verificationToken.setToken(token);
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusHours(1));

        verificationTokenRepository.save(verificationToken);

        // 4. Gửi email xác minh
        String link = "http://localhost:9900/api/v1/auth/verify?token=" + token;
        emailService.send(user.getEmail(), "Vui lòng xác minh email: " + link);

        // 5. Trả về token JWT hoặc thông báo yêu cầu xác minh email
        return new AuthResponse("Vui lòng xác minh email trước khi đăng nhập");

    }

    //    Xac minh email
    public ResponseEntity<?> verifyEmail(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token không hợp lệ"));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token đã hết hạn");
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken);

        return ResponseEntity.ok("Xác minh email thành công!");
    }


    //    Dang nhap
    public AuthResponse login(LoginRequest request) {
//        Tìm user theo email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

//        Kiểm tra mật khẩu
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai mật khẩu");
        }

        String token = jwtUtils.generateToken((UserDetails) user);

        return new AuthResponse(jwtUtils.generateToken((UserDetails) user));

    }

    //    Lấy lại mật khẩu
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));

        passwordResetTokenRepository.save(resetToken);

        String resetLink = "http://localhost:9900/reset-password?token=" + token;
        emailService.send(user.getEmail(), "Click để đặt lại mật khẩu: " + resetLink);
    }

    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Token không hợp lệ"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token đã hết hạn");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        passwordResetTokenRepository.delete(resetToken);
    }

    //    Xem thông tin cá nhân
    public UserDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Không tìm thấy người dùng đang đăng nhập");
        }

        User user = (User) authentication.getPrincipal();

        return new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }

    //    Update thông tin cá nhân
    public ResponseEntity<?> updateProfile(UpdateProfileRequest request, User user) {
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        userRepository.save(user);

        return ResponseEntity.ok("Cập nhật hồ sơ thành công");
    }


}
