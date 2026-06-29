package com.example.snapcart.user.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserResponse {
    public UUID id;
    public String firstName;
    public String lastName;
    public String email;
    public String phone;
    public String status;
}