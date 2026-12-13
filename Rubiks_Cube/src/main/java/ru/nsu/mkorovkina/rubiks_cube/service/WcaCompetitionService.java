package ru.nsu.mkorovkina.rubiks_cube.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import ru.nsu.mkorovkina.rubiks_cube.dto.Page;
import ru.nsu.mkorovkina.rubiks_cube.dto.WcaCompetition;
import ru.nsu.mkorovkina.rubiks_cube.model.CompetitionModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.CompetitionRepository;
import tools.jackson.databind.ObjectMapper;

/**
 * Сервис для получения и синхронизации соревнований по спидкубингу.
 * Загружает данные о соревнованиях WCA и Федерации спидкубинга России,
 * отбирает предстоящие соревнования с дисциплиной 3×3×3
 * и обновляет соответствующие записи в базе данных.
 */
@Slf4j
@Service
public class WcaCompetitionService {
    private static final String BASE_URL =
            "https://raw.githubusercontent.com/robiningelbrecht/wca-rest-api/v1/" +
                    "competitions-page-%d.json";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CompetitionRepository competitionRepository;
    private final RussianCompetitionService russianCompetitionService;

    public WcaCompetitionService(RestTemplate restTemplate, ObjectMapper objectMapper,
                                 CompetitionRepository competitionRepository,
                                 RussianCompetitionService russianCompetitionService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.competitionRepository = competitionRepository;
        this.russianCompetitionService = russianCompetitionService;
    }

    /**
     * Синхронизирует предстоящие соревнования с базой данных.
     * Получает соревнования из внешних источников, обновляет существующие
     * записи, добавляет новые и удаляет записи, отсутствующие
     * в полученном списке.
     */
    @Transactional
    public void syncUpcoming() {
        List<CompetitionModel> allCompetitions = new ArrayList<>();
        allCompetitions.addAll(fetchCompetition());
        allCompetitions.addAll(russianCompetitionService.getRussianCompetitions());
        if (allCompetitions.isEmpty()) {
            return;
        }
        Set<String> syncedIds =
                allCompetitions.stream().map(CompetitionModel::getId).collect(Collectors.toSet());
        Map<String, CompetitionModel> existing = competitionRepository.findAllById(syncedIds)
                .stream()
                .collect(Collectors.toMap(CompetitionModel::getId, c -> c));
        List<CompetitionModel> toSave = new ArrayList<>(allCompetitions.size());
        for (CompetitionModel fresh : allCompetitions) {
            CompetitionModel target = existing.get(fresh.getId());
            if (target != null) {
                target.setName(fresh.getName());
                target.setCity(fresh.getCity());
                target.setCountry(fresh.getCountry());
                target.setFrom(fresh.getFrom());
                target.setTill(fresh.getTill());
                toSave.add(target);
            } else {
                toSave.add(fresh);
            }
        }
        competitionRepository.saveAll(toSave);
        competitionRepository.deleteByIdNotIn(syncedIds);
    }

    /**
     * Загружает предстоящие соревнования WCA с поддержкой пагинации.
     * Пропускает отменённые соревнования и соревнования без дисциплины
     * 3×3×3. Прекращает обработку при достижении прошедших соревнований.
     *
     * @return список предстоящих соревнований WCA
     */
    private List<CompetitionModel> fetchCompetition() {
        LocalDate today = LocalDate.now();
        List<CompetitionModel> result = new ArrayList<>();
        int pageCount = 1;
        boolean keepGoing = true;
        while (keepGoing) {
            Page page = fetchPage(pageCount);
            if (page.getItems() == null || page.getItems().isEmpty()) {
                break;
            }
            for (WcaCompetition wcaCompetition : page.getItems()) {
                if (wcaCompetition.isCanceled()) {
                    continue;
                }
                if (!wcaCompetition.getEvents().contains("333")) {
                    continue;
                }
                LocalDate start = LocalDate.parse(wcaCompetition.getDate().getFrom());
                if (start.isBefore(today)) {
                    keepGoing = false;
                    break;
                }
                result.add(toEntity(wcaCompetition));
            }
            pageCount++;
        }
        return result;
    }

    /**
     * Загружает страницу соревнований WCA и преобразует JSON в DTO.
     *
     * @param page номер загружаемой страницы
     * @return DTO страницы соревнований
     * @throws IllegalStateException если не удалось загрузить или обработать данные страницы
     */
    private Page fetchPage(int page) {
        String url = String.format(BASE_URL, page);
        try {
            String json = restTemplate.getForObject(url, String.class);
            return objectMapper.readValue(json, Page.class);
        } catch (Exception e) {
            log.debug("Ошибка загрузки страницы соревнований WCA: {}", e.getMessage());
            throw new IllegalStateException("Не удалось загрузить страницу соревнований WCA");
        }
    }

    private CompetitionModel toEntity(WcaCompetition wcaCompetition) {
        CompetitionModel c = new CompetitionModel();
        c.setId(wcaCompetition.getId());
        c.setName(wcaCompetition.getName());
        c.setCity(wcaCompetition.getCity());
        c.setCountry(wcaCompetition.getCountry());
        c.setFrom(LocalDate.parse(wcaCompetition.getDate().getFrom()));
        c.setTill(LocalDate.parse(wcaCompetition.getDate().getTill()));
        return c;
    }
}
