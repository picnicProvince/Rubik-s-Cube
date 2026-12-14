package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO запроса на обновление токена доступа.
 * Содержит refresh-токен, используемый для получения нового access-токена.
 */
@Data
public class UpdateRequest {
    private String refreshToken;
}
