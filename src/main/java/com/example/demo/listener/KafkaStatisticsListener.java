package com.example.demo.listener;

import com.example.demo.entity.stat.BookingStat;
import com.example.demo.entity.stat.UserRegistrationStat;
import com.example.demo.event.BookingEvent;
import com.example.demo.event.UserRegistrationEvent;
import com.example.demo.repository.stat.BookingStatRepository;
import com.example.demo.repository.stat.UserStatRepository;
import com.fasterxml.jackson.databind.ObjectMapper; // Добавь этот импорт
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaStatisticsListener {

    private final UserStatRepository userStatRepository;
    private final BookingStatRepository bookingStatRepository;
    private final ObjectMapper objectMapper; // 1. Добавляем маппер

    @KafkaListener(topics = "user-registrations", groupId = "hotel-stat-group")
    public void listenUserRegistration(String message) { // 2. Принимаем String
        try {
            UserRegistrationEvent event = objectMapper.readValue(message, UserRegistrationEvent.class);

            log.info("Kafka: получено событие регистрации юзера {}", event.getUserId());
            UserRegistrationStat stat = new UserRegistrationStat();
            stat.setUserId(event.getUserId());
            userStatRepository.save(stat);
        } catch (Exception e) {
            log.error("Ошибка обработки регистрации: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "room-bookings", groupId = "hotel-stat-group")
    public void listenBooking(String message) {
        try {
            BookingEvent event = objectMapper.readValue(message, BookingEvent.class);

            log.info("Kafka: получено событие бронирования комнаты {}", event.getRoomId());
            BookingStat stat = new BookingStat();
            stat.setUserId(event.getUserId());
            stat.setRoomId(event.getRoomId());
            stat.setCheckInDate(event.getCheckIn());
            stat.setCheckOutDate(event.getCheckOut());
            bookingStatRepository.save(stat);
        } catch (Exception e) {
            log.error("Ошибка обработки бронирования: {}", e.getMessage());
        }
    }
}