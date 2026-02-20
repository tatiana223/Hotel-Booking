package com.example.demo.repository;

import com.example.demo.entity.Hotel;
import com.example.demo.entity.HotelFilter;
import org.springframework.data.jpa.domain.Specification;

public interface HotelSpecifications {
    static Specification<Hotel> withFilter(HotelFilter filter) {
        return ((root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            if (filter.getId() != null) predicates.add(criteriaBuilder.equal(root.get("id"), filter.getId()));
            if (filter.getName() != null) predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            if (filter.getCity() != null) predicates.add(criteriaBuilder.equal(root.get("city"), filter.getCity()));

            return criteriaBuilder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        });
    }
}
