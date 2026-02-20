package com.example.demo.repository.stat;

import com.example.demo.entity.User;
import com.example.demo.entity.stat.UserRegistrationStat;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserStatRepository extends MongoRepository<UserRegistrationStat, String> {

}
