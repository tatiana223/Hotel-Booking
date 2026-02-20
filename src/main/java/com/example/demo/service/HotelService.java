package com.example.demo.service;

import com.example.demo.dto.HotelListResponse;
import com.example.demo.dto.HotelRequest;
import com.example.demo.dto.HotelResponse;
import com.example.demo.entity.Hotel;
import com.example.demo.entity.HotelFilter;
import com.example.demo.map.HotelMapper;
import com.example.demo.repository.HotelRepository;
import com.example.demo.repository.HotelSpecifications;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    public HotelListResponse findAll(HotelFilter filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Hotel> hotelPage = hotelRepository.findAll(HotelSpecifications.withFilter(filter), pageable);

        List<HotelResponse> content = hotelPage.getContent().stream()
                .map(hotelMapper::toResponse)
                .collect(Collectors.toList());

        return new HotelListResponse(content, hotelPage.getTotalElements());
    }

    public HotelResponse findById(Long id) {
        return hotelMapper.toResponse(hotelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + id)));
    }

    public HotelResponse createHotel(HotelRequest request) {
        Hotel hotel = hotelMapper.toEntity(request);
        hotel.setRating(0.0);
        hotel.setNumberOfRatings(0);
        return hotelMapper.toResponse(hotelRepository.save(hotel));
    }

    public HotelResponse updateHotel(Long id, HotelRequest request) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + id));

        hotel.setName(request.getName());
        hotel.setTitle(request.getTitle());
        hotel.setCity(request.getCity());
        hotel.setAddress(request.getAddress());
        hotel.setDistanceFromCenter(request.getDistanceFromCenter());

        return hotelMapper.toResponse(hotelRepository.save(hotel));
    }

    public void delete(Long id) {
        hotelRepository.deleteById(id);
    }

    public HotelResponse setRating(Long hotelId, Integer newMark) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found"));

        double totalRating = hotel.getRating() * hotel.getNumberOfRatings();

        totalRating = totalRating + newMark;

        double newRating = totalRating / (hotel.getNumberOfRatings() + 1);

        hotel.setRating(Math.round(newRating * 10.0) / 10.0);

        hotel.setNumberOfRatings(hotel.getNumberOfRatings() + 1);

        return hotelMapper.toResponse(hotelRepository.save(hotel));
    }


}
