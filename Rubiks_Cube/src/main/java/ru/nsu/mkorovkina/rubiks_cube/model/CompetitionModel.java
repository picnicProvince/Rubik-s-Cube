package ru.nsu.mkorovkina.rubiks_cube.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Data;

/**
 * Сущность соревнования по скоростной сборке кубика Рубика.
 * Хранит названние, город и страну проведения,
 * даты начала и окончания соревнования.
 */
@Data
@Entity
@Table(name = "competitions")
public class CompetitionModel {
    @Id
    @Column(nullable = false)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String country;

    @Column(name = "date_from", nullable = false)
    private LocalDate from;

    @Column(name = "date_till", nullable = false)
    private LocalDate till;
}
