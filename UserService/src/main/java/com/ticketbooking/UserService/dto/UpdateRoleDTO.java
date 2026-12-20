package com.ticketbooking.UserService.dto;

import com.ticketbooking.UserService.enums.RoleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class UpdateRoleDTO {

    @NotNull(message = "Role name is required")
    private RoleType name;

    @Size(max = 255, message = "max 255")
    private String description;
}
