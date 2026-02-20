package com.example.demo.service;

import com.example.demo.dto.RoomListResponse;
import com.example.demo.dto.RoomRequest;
import com.example.demo.dto.RoomResponse;
import com.example.demo.entity.Hotel;
import com.example.demo.entity.Room;
import com.example.demo.entity.RoomFilter;
import com.example.demo.map.RoomMapper;
import com.example.demo.repository.HotelRepository;
import com.example.demo.repository.RoomRepository;
import com.example.demo.repository.RoomSpecifications;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    public RoomResponse create(Long hotelId, RoomRequest request) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + hotelId));
        Room room = roomMapper.toEntity(request);
        room.setHotel(hotel);

        return roomMapper.toResponse(roomRepository.save(room));
    }

    public RoomResponse findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id: " + id));
        return roomMapper.toResponse(room);
    }

    public RoomResponse update(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room mot found with id: " + id));

        room.setName(request.getName());
        room.setDescription(request.getDescription());
        room.setNumber(request.getNumber());
        room.setPrice(request.getPrice());
        room.setCapacity(request.getCapacity());

        return roomMapper.toResponse(roomRepository.save(room));
    }

    public void delete(Long id) {
        roomRepository.deleteById(id);
    }


    public RoomListResponse findAll(RoomFilter filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Room> roomPage = roomRepository.findAll(RoomSpecifications.withFilter(filter), pageable);

        List<RoomResponse> content = roomPage.getContent().stream()
                .map(roomMapper::toResponse)
                .collect(Collectors.toList());

        return new RoomListResponse(content, roomPage.getTotalElements());
    }
}
