package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.dto.SolveRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.SolveResponse;
import ru.nsu.mkorovkina.rubiks_cube.model.SolveModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserStatisticsModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.SolveRepository;

/**
 * Сервис для управления сборками кубика Рубика.
 * Обеспечивает создание, получение и удаление сборок,
 * проверку их принадлежности пользователю и пагинацию.
 * При изменении сборок обновляет статистику пользователя.
 */
@Service
public class SolveService {
    private final SolveRepository solveRepository;
    private final UserService userService;
    private final UserStatisticsService userStatisticsService;

    public SolveService(SolveRepository solveRepository, UserService userService,
                        UserStatisticsService userStatisticsService) {
        this.solveRepository = solveRepository;
        this.userService = userService;
        this.userStatisticsService = userStatisticsService;
    }

    /**
     * Создаёт и сохраняет новую сборку текущего пользователя.
     * После сохранения обновляет статистику пользователя.
     *
     * @param username имя пользователя
     * @param solveRequest данные новой сборки
     * @return данные созданной сборки
     */
    @Transactional
    public SolveResponse createSolve(String username, SolveRequest solveRequest) {
        UserModel user = userService.findByUsername(username);
        UserStatisticsModel statistics =
                userStatisticsService.getUserStatisticsForUpdate(user.getId());
        SolveModel solve = new SolveModel();
        solve.setScramble(solveRequest.getScramble());
        solve.setMoves(solveRequest.getMoves());
        solve.setBuildDate(solveRequest.getBuildDate());
        solve.setTimeMs(solveRequest.getTimeMs());
        solve.setUser(user);
        SolveModel saved = solveRepository.save(solve);
        userStatisticsService.updateWhenAddSolve(statistics, saved.getTimeMs());
        return toResponse(saved);
    }

    /**
     * Возвращает последние 100 сборок пользователя,
     * отсортированные по дате создания в порядке убывания.
     *
     * @param username имя пользователя
     * @return список последних сборок
     */
    public List<SolveResponse> getUserSolves(String username) {
        UserModel user = userService.findByUsername(username);
        return solveRepository.findTop100ByUserOrderByBuildDateDesc(user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Возвращает страницу сборок пользователя.
     * Сборки отсортированы от новых к старым.
     *
     * @param username имя пользователя
     * @param pageable параметры пагинации
     * @return страница сборок пользователя
     */
    public Page<SolveResponse> getAllUserSolves(String username, Pageable pageable) {
        UserModel user = userService.findByUsername(username);
        return solveRepository
                .findByUserOrderByBuildDateDesc(user, pageable)
                .map(this::toResponse);
    }

    /**
     * Возвращает сборку пользователя по её идентификатору.
     *
     * @param username имя пользователя
     * @param id идентификатор сборки
     * @return данные найденной сборки
     * @throws ResponseStatusException если сборка не найдена
     */
    public SolveResponse getSolveById(String username, Long id) {
        UserModel user = userService.findByUsername(username);
        Optional<SolveModel> solve = solveRepository.findByIdAndUser(id, user);
        SolveModel solveModel;
        if (solve.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Сборка не найдена");
        } else {
            solveModel = solve.get();
        }
        return toResponse(solveModel);
    }

    /**
     * Удаляет сборку пользователя по идентификатору.
     * После удаления обновляет статистику пользователя.
     *
     * @param username имя пользователя
     * @param id идентификатор удаляемой сборки
     * @throws ResponseStatusException если сборка не найдена
     */
    @Transactional
    public void deleteSolveById(String username, Long id) {
        UserModel user = userService.findByUsername(username);
        UserStatisticsModel statistics =
                userStatisticsService.getUserStatisticsForUpdate(user.getId());
        Optional<SolveModel> solve = solveRepository.findByIdAndUser(id, user);
        SolveModel solveModel;
        if (solve.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Сборка не найдена");
        } else {
            solveModel = solve.get();
        }
        int timeMs = solveModel.getTimeMs();
        solveRepository.delete(solveModel);
        solveRepository.flush();
        userStatisticsService.updateWhenDeleteSolve(statistics, timeMs, user);
    }

    private SolveResponse toResponse(SolveModel solve) {
        SolveResponse solveResponse = new SolveResponse();
        solveResponse.setId(solve.getId());
        solveResponse.setScramble(solve.getScramble());
        solveResponse.setMoves(solve.getMoves());
        solveResponse.setTimeMs(solve.getTimeMs());
        solveResponse.setBuildDate(solve.getBuildDate());
        return solveResponse;
    }
}
