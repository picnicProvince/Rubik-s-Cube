package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO запроса на авторизацию пользователя.
 * Содержит учётные данные, необходимые для входа в систему.
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
