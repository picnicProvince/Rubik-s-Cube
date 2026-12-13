package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO ответа с информацией о профиле пользователя.
 * Предназначен для отображения основных данных профиля.
 */
@Data
public class ProfileResponse {
    private Long id;
    private String username;
    private String role;
}
