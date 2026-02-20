package com.example.demo.dto;

import com.example.demo.entity.RoleType;
import lombok.Data;

import java.util.Set;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private Set<RoleType> roles;
}
