package com.example.demo.repository;

import com.example.demo.entity.Room;
import com.example.demo.entity.RoomFilter;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public interface RoomSpecifications {
    static Specification<Room> withFilter(RoomFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getId() != null) {
                predicates.add(cb.equal(root.get("id"), filter.getId()));
            }
            if (filter.getName() != null) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }
            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }
            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }
            if (filter.getCapacity() != null) {
                predicates.add(cb.equal(root.get("capacity"), filter.getCapacity()));
            }
            if (filter.getHotelId() != null) {
                predicates.add(cb.equal(root.get("hotel").get("id"), filter.getHotelId()));
            }

            // Логика для дат (пункты 160-161)
            if (filter.getCheckIn() != null && filter.getCheckOut() != null) {
                // Генерируем список дат в запросе
                List<LocalDate> requestedDates = filter.getCheckIn()
                        .datesUntil(filter.getCheckOut().plusDays(1))
                        .toList();

                // Комната не должна иметь дат из списка requestedDates в своей коллекции unavailableDates
                // Используем subquery или проверку через member of (в зависимости от реализации сущности)
                // Для простоты в рамках JPA Specification:
                for (LocalDate date : requestedDates) {
                    predicates.add(cb.isNotMember(date, root.get("unavailableDates")));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}