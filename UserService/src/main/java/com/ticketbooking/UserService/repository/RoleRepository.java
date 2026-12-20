package com.ticketbooking.UserService.repository;

import com.ticketbooking.UserService.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
}
