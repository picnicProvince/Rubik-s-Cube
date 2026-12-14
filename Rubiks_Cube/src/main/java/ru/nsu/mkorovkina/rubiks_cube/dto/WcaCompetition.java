package ru.nsu.mkorovkina.rubiks_cube.dto;

import java.util.List;
import lombok.Data;

/**
 * DTO соревнования WCA.
 * Содержит информацию о названии, месте, датах проведения,
 * статусе отмены и дисциплинах соревнования.
 * Используется при получении данных из внешнего источника.
 */
@Data
public class WcaCompetition {
    private String id;
    private String name;
    private String city;
    private String country;
    private Date date;
    private boolean isCanceled;
    private List<String> events;
}
