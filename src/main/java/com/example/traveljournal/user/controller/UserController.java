package com.example.traveljournal.user.controller;

import com.example.traveljournal.user.dto.CreateUserRequest;
import com.example.traveljournal.user.dto.LoginRequest;
import com.example.traveljournal.user.dto.UpdateUserRequest;
import com.example.traveljournal.user.dto.UserResponse;
import com.example.traveljournal.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/user/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return service.getUser(id);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return service.getAllUsers();
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest req) {
        return service.createUser(req);
    }

    @PutMapping("/user/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        return service.updateUser(id, req);
    }

    @DeleteMapping("/user/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
