package ru.nsu.mkorovkina.rubiks_cube.dto;

import java.util.List;
import lombok.Data;

/**
 * DTO страницы результатов, полученных из внешнего источника WCA.
 * Содержит параметры пагинации, общее количество соревнований
 * и список соревнований на текущей странице.
 */
@Data
public class Page {
    private Pagination pagination;
    private int total;
    private List<WcaCompetition> items;
}
