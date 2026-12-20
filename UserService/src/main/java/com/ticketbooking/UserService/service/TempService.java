package com.ticketbooking.UserService.service;

import com.ticketbooking.UserService.dto.CreateUserRequestDTO;
import com.ticketbooking.UserService.dto.UpdateUserRequestDTO;
import com.ticketbooking.UserService.entity.User;
import com.ticketbooking.UserService.mapper.UserMapper;
import com.ticketbooking.UserService.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TempService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public TempService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserById(UUID id) {
        return userRepository.findById(id);
    }

    private User getUserByIdOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    public Page<User> getUserPage(int page, int size) {
        return userRepository.findAll(
                PageRequest.of(page, size, Sort.by("email"))
        );
    }

    @Transactional
    public User updateUser(UUID id, UpdateUserRequestDTO request) {
        User user = getUserByIdOrThrow(id);
        UserMapper.updateEntity(user, request);
        try {
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "conflict in data",
                    ex
            );
        }
        return user;
    }

    @Transactional
    public void delete(UUID id) {
        User user = getUserByIdOrThrow(id);
        userRepository.delete(user);
    }

    public User createUser(CreateUserRequestDTO request) {
        User user = UserMapper.toEntity(request, encoder.encode(request.getPassword()));
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exist"
                );
            }
            throw ex;
        }
        return user;
    }
}
