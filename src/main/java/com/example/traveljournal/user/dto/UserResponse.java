package com.example.traveljournal.user.dto;

public record UserResponse(
        Long id,
        String name,
        String surname,
        String email
) {}
