package com.example.demo.config;

import com.example.demo.map.HotelMapper;
import com.example.demo.map.BookingMapper;
import com.example.demo.map.RoomMapper;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapStructConfig {

    @Bean
    public HotelMapper hotelMapper() {
        return Mappers.getMapper(HotelMapper.class);
    }

    @Bean
    public BookingMapper bookingMapper() {
        return Mappers.getMapper(BookingMapper.class);
    }

    @Bean
    public RoomMapper roomMapper() {
        return Mappers.getMapper(RoomMapper.class);
    }
}