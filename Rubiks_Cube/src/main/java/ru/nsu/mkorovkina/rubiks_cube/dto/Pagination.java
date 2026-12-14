package ru.nsu.mkorovkina.rubiks_cube.dto;

import lombok.Data;

/**
 * DTO с параметрами постраничной загрузки данных.
 * Содержит номер текущей страницы и количество элементов на ней.
 */
@Data
public class Pagination {
    private int page;
    private int size;
}
