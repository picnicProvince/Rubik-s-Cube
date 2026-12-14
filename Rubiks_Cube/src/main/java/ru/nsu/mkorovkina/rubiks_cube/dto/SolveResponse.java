package ru.nsu.mkorovkina.rubiks_cube.dto;

import java.time.Instant;
import lombok.Data;

/**
 * DTO ответа с информацией о сохранённой сборке кубика Рубика.
 * Содержит идентификатор результата, скрамбл,
 * последовательность ходов, время и дату сборки.
 */
@Data
public class SolveResponse {
    private Long id;
    private String scramble;
    private String moves;
    private Integer timeMs;
    private Instant buildDate;
}
