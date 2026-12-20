package com.ticketbooking.UserService.service;

import com.ticketbooking.UserService.dto.CreateRoleDTO;
import com.ticketbooking.UserService.dto.UpdateRoleDTO;
import com.ticketbooking.UserService.entity.Role;
import com.ticketbooking.UserService.mapper.RoleMapper;
import com.ticketbooking.UserService.repository.RoleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role createRole(CreateRoleDTO roleDTO) {
        Role role = RoleMapper.toEntity(roleDTO);
        try {
            roleRepository.saveAndFlush(role);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflict in Data"
            );
        }
        return role;
    }

    public Optional<Role> getRoleById(UUID id) {
        return roleRepository.findById(id);
    }

    private Role getRoleByIdOrThrow(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found"
                ));
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public PagedModel<Role> getRolePage(int page, int size) {
        Page<Role> userPage = roleRepository.findAll(
                PageRequest.of(page, size, Sort.by("name"))
        );
        return new PagedModel<>(userPage);
    }

    public Role updateRole(UUID id, UpdateRoleDTO roleDTO) {
        Role role = getRoleByIdOrThrow(id);
        RoleMapper.updateRole(role, roleDTO);

        try {
            roleRepository.saveAndFlush(role);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "conflict in data"
            );
        }
        return role;
    }

    public void deleteRole(UUID id) {
        Role role = getRoleByIdOrThrow(id);
        roleRepository.delete(role);
    }


}
