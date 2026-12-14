package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO ответа со статистикой пользователя.
 * Содержит количество выполненных сборок, число изученных
 * алгоритмов, лучший результат и среднее время сборки.
 */
@Data
public class UserStatisticsResponse {
    private long totalSolves;
    private long learnedAlgorithms;
    private Integer bestSolve;
    private Double averageTime;
}
