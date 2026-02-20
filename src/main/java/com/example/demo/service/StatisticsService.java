package com.example.demo.service;

import com.example.demo.entity.stat.BookingStat;
import com.example.demo.entity.stat.UserRegistrationStat;
import com.example.demo.repository.stat.BookingStatRepository;
import com.example.demo.repository.stat.UserStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final UserStatRepository userStatRepository;
    private final BookingStatRepository bookingStatRepository;

    public String exportToCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("Event Type,User ID,Room ID,Check-In,Check-Out\n");

        for (UserRegistrationStat s : userStatRepository.findAll()) {
            csv.append("REGISTRATION,").append(s.getUserId()).append(",,, \n");
        }

        for (BookingStat b : bookingStatRepository.findAll()) {
            csv.append("BOOKING,")
                    .append(b.getUserId()).append(",")
                    .append(b.getRoomId()).append(",")
                    .append(b.getCheckInDate()).append(",")
                    .append(b.getCheckOutDate()).append("\n");
        }

        return csv.toString();
    }

}
