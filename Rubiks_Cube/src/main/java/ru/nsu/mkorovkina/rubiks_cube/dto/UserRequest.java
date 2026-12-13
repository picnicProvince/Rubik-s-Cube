package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO запроса на регистрацию нового пользователя.
 * Содержит имя пользователя, пароль и электронную почту.
 */
@Data
public class UserRequest {
    private String name;
    private String password;
    private String email;
}
