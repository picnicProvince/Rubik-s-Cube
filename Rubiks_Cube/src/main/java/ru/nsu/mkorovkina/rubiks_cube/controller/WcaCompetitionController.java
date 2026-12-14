package ru.nsu.mkorovkina.rubiks_cube.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.model.CompetitionModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.CompetitionRepository;

/**
 * REST-контроллер для получения информации о соревнованиях по скоростной сборке кубика Рубика.
 * Позволяет просматривать предстоящие соревнования
 * с возможностью фильтрации по стране проведения.
 */
@RestController
@RequestMapping("/api/competitions")
public class WcaCompetitionController {
    private final CompetitionRepository competitionRepository;

    public WcaCompetitionController(CompetitionRepository competitionRepository) {
        this.competitionRepository = competitionRepository;
    }

    /**
     * Возвращает список предстоящих соревнований, отсортированных по дате начала.
     * Если указана страна, возвращает только соревнования в этой стране.
     *
     * @param country страна проведения соревнований;
     *                если не указана, возвращаются соревнования всех стран
     * @return список предстоящих соревнований
     */
    @GetMapping("/upcoming")
    public List<CompetitionModel> upcoming(@RequestParam(required = false) String country) {
        LocalDate today = LocalDate.now();
        if (country != null && !country.isBlank()) {
            return competitionRepository
                    .findByCountryAndFromGreaterThanEqualOrderByFromAsc(country, today);
        }
        return competitionRepository.findByFromGreaterThanEqualOrderByFromAsc(today);
    }
}
