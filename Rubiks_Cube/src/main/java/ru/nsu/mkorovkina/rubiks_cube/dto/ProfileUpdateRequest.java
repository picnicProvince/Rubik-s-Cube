package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO запроса на изменение профиля пользователя.
 * Содержит новые значения имени пользователя и электронной почты.
 */
@Data
public class ProfileUpdateRequest {
    private  String username;
    private String email;
}
