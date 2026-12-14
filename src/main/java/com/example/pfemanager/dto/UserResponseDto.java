package com.example.pfemanager.dto;

import com.example.pfemanager.model.Role;

public record UserResponseDto(Long id, String email, Role role) {
}
