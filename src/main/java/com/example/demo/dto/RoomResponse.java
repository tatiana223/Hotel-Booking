package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class RoomResponse {
    private Long id;
    private String name;
    private String description;
    private Integer number;
    private BigDecimal price;
    private Integer capacity;
    private List<LocalDate> unavailableDates;
    private Long hotelId;
}