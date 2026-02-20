package com.example.demo.dto;

import com.example.demo.entity.RoleType;
import lombok.Data;

@Data
public class UserRequest {
    private String username;
    private String password;
    private String email;
    private RoleType role;
}
