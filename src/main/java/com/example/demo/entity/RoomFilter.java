package com.example.demo.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class RoomFilter {
    private Long id;
    private String name;
    private Double minPrice;
    private Double maxPrice;
    private Integer capacity;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Long hotelId;
}