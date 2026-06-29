package com.example.snapcart.user.mapper;

import com.example.snapcart.user.dto.UserResponse;
import com.example.snapcart.user.entity.User;

public class mapper {

    public static  UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setStatus(user.getStatus().name());
        return response;
    }

}