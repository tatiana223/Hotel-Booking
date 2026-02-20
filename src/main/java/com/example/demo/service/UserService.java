package com.example.demo.service;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.error.AlreadyExistsException;
import com.example.demo.event.UserRegistrationEvent;
import com.example.demo.map.UserMapper;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public UserResponse create(UserRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AlreadyExistsException("Username is already taken");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.getRoles().add(request.getRole());
        User savedUser = userRepository.save(user);
        try {
            UserRegistrationEvent event = new UserRegistrationEvent(savedUser.getId());
            String jsonEvent = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("user-registrations", jsonEvent);
            System.out.println("KAFKA: Отправлено сообщение: " + jsonEvent);
        } catch (Exception e) {
            System.err.println("Ошибка при отправке в Kafka: " + e.getMessage());
        }

        return userMapper.toResponse(savedUser);
    }

    public UserResponse findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found with username: " + username));

        return userMapper.toResponse(user);
    }
}
