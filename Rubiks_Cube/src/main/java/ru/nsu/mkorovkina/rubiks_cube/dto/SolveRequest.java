package ru.nsu.mkorovkina.rubiks_cube.dto;

import java.time.Instant;
import lombok.Data;

/**
 * DTO запроса на сохранение результата сборки кубика Рубика.
 * Содержит данные о перемешивании, выполненных ходах,
 * времени сборки и дате её выполнения.
 */
@Data
public class SolveRequest {
    private String scramble;
    private String moves;
    private Integer timeMs;
    private Instant buildDate;
}
