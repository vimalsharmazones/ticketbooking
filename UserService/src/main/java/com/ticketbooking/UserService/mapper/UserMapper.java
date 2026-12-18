package com.ticketbooking.UserService.mapper;

import com.ticketbooking.UserService.dto.CreateUserRequestDTO;
import com.ticketbooking.UserService.dto.UpdateUserRequestDTO;
import com.ticketbooking.UserService.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static User toEntity(CreateUserRequestDTO request, String passwordHash) {
        return new User(request.getFullName(), request.getEmail(), passwordHash,
                request.getGender(), request.getPhoneNumber(), request.getDateOfBirth(),
                request.getAge(), request.getAddress());
    }

    public static void updateEntity(User user, UpdateUserRequestDTO request) {
        user.updateProfile(request.fullName(), request.email(), request.gender(),
                request.phoneNumber(), request.dateOfBirth(), request.age(), request.address());
    }
}
