package ru.nsu.mkorovkina.rubiks_cube.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Сущность статистики пользователя.
 * Хранит общее количество сборок, суммарное время,
 * лучший и средний результаты, а также количество изученных алгоритмов.
 * Идентификатор статистики совпадает с идентификатором пользователя.
 */
@Data
@Entity
@Table(name = "user_statistics")
public class UserStatisticsModel {
    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserModel user;

    @Column(nullable = false)
    private long totalSolves = 0;

    @Column(nullable = false)
    private long totalTimeMs = 0;

    @Column(nullable = false)
    private long learnedAlgorithms = 0;

    private Integer bestSolve;

    private Double averageTime;
}
