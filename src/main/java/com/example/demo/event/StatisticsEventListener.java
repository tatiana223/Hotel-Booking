package com.example.demo.event;

import com.example.demo.entity.stat.BookingStat;
import com.example.demo.entity.stat.UserRegistrationStat;
import com.example.demo.repository.stat.BookingStatRepository;
import com.example.demo.repository.stat.UserStatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StatisticsEventListener {

    private final UserStatRepository userStatRepository;
    private final BookingStatRepository bookingStatRepository;

    @EventListener
    public void handleUserRegistration(UserRegistrationEvent event) {
        UserRegistrationStat stat = new UserRegistrationStat();
        stat.setUserId(event.getUserId());
        userStatRepository.save(stat);
        log.info("Событие: Новый пользователь зарегистрирован. ID: {}", event.getUserId());
    }

    @EventListener
    public void handleBooking(BookingEvent event) {
        BookingStat stat = new BookingStat();
        stat.setUserId(event.getUserId());
        stat.setRoomId(event.getRoomId());
        stat.setCheckInDate(event.getCheckIn());
        stat.setCheckOutDate(event.getCheckOut());
        bookingStatRepository.save(stat);
        log.info("Событие: Создано новое бронирование. UserID: {}, RoomID: {}", event.getUserId(), event.getRoomId());
    }
}
