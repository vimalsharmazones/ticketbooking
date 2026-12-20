package com.ticketbooking.UserService.mapper;

import com.ticketbooking.UserService.dto.CreateRoleDTO;
import com.ticketbooking.UserService.dto.UpdateRoleDTO;
import com.ticketbooking.UserService.entity.Role;

public class RoleMapper {
    public static Role toEntity(CreateRoleDTO roleDTO) {
        return new Role(roleDTO.getName(), roleDTO.getDescription());
    }

    public static void updateRole(Role role, UpdateRoleDTO roleDTO) {
        role.updateUser(roleDTO.getName(), roleDTO.getDescription());
    }
}
