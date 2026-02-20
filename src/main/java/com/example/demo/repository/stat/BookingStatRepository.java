package com.example.demo.repository.stat;

import com.example.demo.entity.stat.BookingStat;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BookingStatRepository extends MongoRepository<BookingStat, String> {
}
