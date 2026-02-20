package com.example.demo.entity.stat;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "user_stats")
public class UserRegistrationStat {
    @Id
    private String id;
    private Long userId;
}
