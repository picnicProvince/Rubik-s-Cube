package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO для представления периода проведения соревнования.
 * Содержит даты начала и окончания соревнования.
 */
@Data
public class Date {
    private String from;
    private String till;
}
