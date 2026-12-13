package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO ответа при успешной авторизации или регистрации пользователя.
 * Содержит информацию о пользователе и токены для доступа
 * к защищённым ресурсам приложения.
 */
@Data
public class AuthResponse {
    private String username;
    private String role;
    private String accessToken;
    private String refreshToken;
}
