package com.example.snapcart.user.service;

import com.example.snapcart.exception.ResourceNotFoundException;
import com.example.snapcart.user.dto.CreateUserRequest;
import com.example.snapcart.user.dto.UpdateUserRequest;
import com.example.snapcart.user.dto.UserResponse;
import com.example.snapcart.user.entity.User;
import com.example.snapcart.user.enums.UserStatus;
import com.example.snapcart.user.mapper.mapper;
import com.example.snapcart.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(CreateUserRequest request) {

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);

        return mapper.mapToResponse(user);
    }

    public UserResponse getUserById(UUID id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", "id", id));

        return mapper.mapToResponse(user);
    }

    public UserResponse updateUser(UUID id, UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", "id", id));

        // Check duplicate phone
        if (request.getPhone() != null &&
                !request.getPhone().equals(user.getPhone())) {

            userRepository.findByPhone(request.getPhone())
                    .ifPresent(u -> {
                        throw new RuntimeException("Phone number already exists");
                    });
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());

        user = userRepository.save(user);

        return mapper.mapToResponse(user);
    }

    public void deleteUser(UUID id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", "id", id));

        user.setIsDeleted(true);

        userRepository.save(user);
    }

    public Page<UserResponse> getAllUsers(int page,
                                          int size,
                                          String sortBy,
                                          String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return userRepository.findAll(pageable)
                .map(mapper::mapToResponse);
    }

    public List<UserResponse> searchUsers(String keyword) {

        return userRepository
                .findByFirstNameContainingIgnoreCase(keyword)
                .stream()
                .map(mapper::mapToResponse)
                .toList();
    }
}