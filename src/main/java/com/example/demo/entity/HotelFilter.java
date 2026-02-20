package com.example.demo.entity;

import lombok.Data;

@Data
public class HotelFilter {
    private Long id;
    private String name;
    private String title;
    private String city;
    private String address;
    private Double distanceFromCenter;
    private Double rating;
    private Integer numberOfRatings;
}
