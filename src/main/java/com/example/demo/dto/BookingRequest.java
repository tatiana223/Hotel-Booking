package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingRequest {
    private Long roomId;
    private Long userId;
    private LocalDate checkInData;
    private LocalDate checkOutData;


}
