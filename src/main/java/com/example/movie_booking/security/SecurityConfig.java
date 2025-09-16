package com.example.movie_booking.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Các API công khai
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/api/v1/auth/verify"
                        ).permitAll()

                        // Phân quyền theo vai trò
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/user/**").hasAnyRole("USER", "ADMIN", "THEATER_OWNER")
                        .requestMatchers("/api/v1/theater-owner/**").hasRole("THEATER_OWNER")

                        // Các API phim cho người dùng (GET, tìm kiếm, lọc, chi tiết)
                        .requestMatchers(
                                "/api/v1/movies",
                                "/api/v1/movies/search",
                                "/api/v1/movies/filter",
                                "/api/v1/movies/{id}"
                        ).hasAnyRole("USER", "ADMIN", "THEATER_OWNER")

                        // Các API rạp cần ADMIN, THEATER_OWNER
                        .requestMatchers(
                                "/api/v1/cinemas/**",
                                "/api/v1/rooms/**",
                                "/api/v1/seats/**"
                        ).hasAnyRole("ADMIN", "THEATER_OWNER")

                        // Các API phim cần ADMIN (POST, PUT, DELETE)
                        .requestMatchers(
                                "/api/v1/movies/**"
                        ).hasRole("ADMIN")

                        // Tất cả request khác cần đăng nhập
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
