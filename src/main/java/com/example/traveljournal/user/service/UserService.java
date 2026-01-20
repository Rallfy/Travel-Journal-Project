package com.example.traveljournal.user.service;

import com.example.traveljournal.user.dto.CreateUserRequest;
import com.example.traveljournal.user.dto.LoginRequest;
import com.example.traveljournal.user.dto.UpdateUserRequest;
import com.example.traveljournal.user.dto.UserResponse;
import com.example.traveljournal.user.entity.UserEntity;
import com.example.traveljournal.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        var user = repo.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return repo.findAll().stream().map(UserService::toResponse).toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new EmailAlreadyUsedException(req.email());
        }

        var entity = new UserEntity(req.name(), req.surname(), req.email(), req.password());
        var saved = repo.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest req) {
        var user = repo.findById(id).orElseThrow(() -> new UserNotFoundException(id));

        user.setName(req.name());
        user.setSurname(req.surname());

        var saved = repo.save(user);
        return toResponse(saved);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!repo.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest req) {
        var user = repo.findByEmail(req.email()).orElseThrow(InvalidCredentialsException::new);

        if (!user.getPassword().equals(req.password())) {
            throw new InvalidCredentialsException();
        }

        return toResponse(user);
    }

    private static UserResponse toResponse(UserEntity e) {
        return new UserResponse(e.getId(), e.getName(), e.getSurname(), e.getEmail());
    }
}
