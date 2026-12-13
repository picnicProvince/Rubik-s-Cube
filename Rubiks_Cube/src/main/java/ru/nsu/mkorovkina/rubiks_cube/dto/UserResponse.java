package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO ответа с основной информацией о пользователе.
 * Содержит идентификатор, имя, электронную почту и роль
 * без передачи пароля пользователя.
 */
@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
}
