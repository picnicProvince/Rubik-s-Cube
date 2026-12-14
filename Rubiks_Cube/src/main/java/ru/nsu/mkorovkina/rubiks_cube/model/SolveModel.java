package ru.nsu.mkorovkina.rubiks_cube.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Data;

/**
 * Сущность результата сборки кубика Рубика.
 * Хранит время решения, скрамбл, последовательность ходов,
 * дату создания результата и пользователя, которому он принадлежит.
 */
@Data
@Entity
@Table(name = "solves")
public class SolveModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String scramble;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String moves;

    @Column(nullable = false)
    private Integer timeMs;

    @Column(nullable = false)
    private Instant buildDate;
}
