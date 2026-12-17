package com.ticketbooking.UserService.service;

import com.ticketbooking.UserService.dto.CreateUserRequestDTO;
import com.ticketbooking.UserService.dto.UpdateUserRequestDTO;
import com.ticketbooking.UserService.entity.User;
import com.ticketbooking.UserService.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserById(UUID id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Page<User> getUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size, Sort.by("email")));
    }

    private User requireUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public User updateUser(UUID id, UpdateUserRequestDTO request) {
        User user = requireUser(id);
        user.updateProfile(request.fullName(), request.email(), request.gender(),
                request.phoneNumber(), request.dateOfBirth(), request.age(), request.address());
        try {
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered", ex);
        }
        return user;
    }

    @Transactional
    public void deleteUser(UUID id) {
        userRepository.delete(requireUser(id));
    }

    public User createNewUser(CreateUserRequestDTO user) {

        User newUser = new User(user.getFullName(),
                user.getEmail(), encoder.encode(user.getPassword()), user.getGender(),
                user.getPhoneNumber(), user.getDateOfBirth(), user.getAge(), user.getAddress());
        try {
            return userRepository.saveAndFlush(newUser);
        } catch (DataIntegrityViolationException ex) {
            if (userRepository.existsByEmail(newUser.getEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
            }
            throw ex;
        }
    }
}
