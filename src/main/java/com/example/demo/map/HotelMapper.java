package com.example.demo.map;

import com.example.demo.dto.HotelRequest;
import com.example.demo.dto.HotelResponse;
import com.example.demo.entity.Hotel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "string")
public interface HotelMapper {
    Hotel toEntity(HotelRequest hotelRequest);
    HotelResponse toResponse(Hotel hotel);
}
