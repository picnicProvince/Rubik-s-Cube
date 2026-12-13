package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO ответа с последовательностью перемешивания кубика Рубика.
 * Используется для передачи сгенерированного скрамбла клиенту.
 */
@Data
public class ScrambleResponse {
    private String scramble;
}
