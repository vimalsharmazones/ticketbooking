package com.ticketbooking.UserService.controller;


import com.ticketbooking.UserService.dto.CreateUserRequestDTO;
import com.ticketbooking.UserService.dto.UpdateUserRequestDTO;
import com.ticketbooking.UserService.entity.User;
import com.ticketbooking.UserService.service.TempService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/{id}/user")
public class TempController {

    private final TempService tempService;

    public TempController(TempService tempService) {
        this.tempService = tempService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(
            @Valid @RequestBody CreateUserRequestDTO request
    ) {
        User user = tempService.createUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        return ResponseEntity.of(tempService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUser() {
        return ResponseEntity.ok(tempService.getAllUser());
    }

    @GetMapping("/page")
    public ResponseEntity<PagedModel<User>> getUserPage(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(10) @Max(100) int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(tempService.getUserPage(page, size)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequestDTO requestDTO) {
        return ResponseEntity.ok(tempService.updateUser(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        tempService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
