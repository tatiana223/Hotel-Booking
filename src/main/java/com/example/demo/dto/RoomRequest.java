package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomRequest {
    private String name;
    private String description;
    private Integer number;
    private BigDecimal price;
    private Integer capacity;
}