package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 1. Регистрация юзеров доступна всем
                        .requestMatchers(HttpMethod.POST, "/api/v1/users").permitAll()

                        // 2. Статистика строго только ADMIN
                        .requestMatchers("/api/v1/statistics/**").hasRole("ADMIN")

                        // 3. Отели и комнаты: создание, правка, удаление — только ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/v1/hotels/**", "/api/v1/rooms/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/**", "/api/v1/rooms/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/hotels/**", "/api/v1/rooms/**").hasRole("ADMIN")

                        // 4. Просмотр отелей, комнат и их фильтрация — любому авторизованному
                        .requestMatchers(HttpMethod.GET, "/api/v1/hotels/**", "/api/v1/rooms/**").authenticated()

                        // 5. Бронирование и установка рейтинга — любому авторизованному
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings/**", "/api/v1/hotels/*/rate").authenticated()

                        .anyRequest().authenticated()


                )
                .exceptionHandling(ex -> ex

                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"message\": \"Access denied: Administrator rights required!\"}");
                        })
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"message\": \"Authentication failed: Invalid username or password.\"}");
                        })
                )
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

}
