package com.example.demo.service;

import com.example.demo.dto.BookingRequest;
import com.example.demo.dto.BookingResponse;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Room;
import com.example.demo.entity.User;
import com.example.demo.error.RoomNotAvailableException;
import com.example.demo.event.BookingEvent;
import com.example.demo.map.BookingMapper;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.RoomRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public BookingResponse create(BookingRequest request) {
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        List<LocalDate> requestedDates = request.getCheckInData()
                .datesUntil(request.getCheckOutData().plusDays(1))
                .collect(Collectors.toList());

        boolean isAvailable = room.getUnavailableDates().stream()
                .noneMatch(requestedDates::contains);

        if (!isAvailable) {
            throw new RoomNotAvailableException("Room is already booked for these dates");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(user);
        booking.setCheckInDate(request.getCheckInData());
        booking.setCheckOutDate(request.getCheckOutData());

        room.getUnavailableDates().addAll(requestedDates);
        roomRepository.save(room);
        Booking savedBooking = bookingRepository.save(booking);

        try {
            BookingEvent event = new BookingEvent(
                    user.getId(),
                    room.getId(),
                    request.getCheckInData(),
                    request.getCheckOutData()
            );
            String jsonEvent = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("room-bookings", jsonEvent);
            System.out.println("KAFKA: Отправлено сообщение о бронировании: " + jsonEvent);
        } catch (Exception e) {
            System.err.println("Ошибка при отправке бронирования в Kafka: " + e.getMessage());
        }

        return bookingMapper.toResponse(savedBooking);
    }

    public List<BookingResponse> findAll() {
        return bookingRepository.findAll()
                .stream()
                .map(bookingMapper::toResponse)
                .collect(Collectors.toList());
    }
}
