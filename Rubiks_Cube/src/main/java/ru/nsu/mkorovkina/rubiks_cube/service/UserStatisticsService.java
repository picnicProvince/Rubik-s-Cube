package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserStatisticsResponse;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserStatisticsModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.SolveRepository;
import ru.nsu.mkorovkina.rubiks_cube.repository.UserStatisticsRepository;

/**
 * Сервис для управления статистикой пользователей.
 * Обеспечивает создание, получение и обновление статистики
 * при добавлении и удалении сборок и изученных алгоритмов.
 * Поддерживает блокировку статистики для защиты от конкурентных изменений.
 */
@Service
public class UserStatisticsService {
    private final UserStatisticsRepository userStatisticsRepository;
    private final SolveRepository solveRepository;

    public UserStatisticsService(UserStatisticsRepository userStatisticsRepository,
                                 SolveRepository solveRepository) {
        this.userStatisticsRepository = userStatisticsRepository;
        this.solveRepository = solveRepository;
    }

    /**
     * Возвращает статистику пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return статистика пользователя в формате DTO
     * @throws ResponseStatusException если статистика не найдена
     */
    public UserStatisticsResponse getUserStatistics(Long id) {
        Optional<UserStatisticsModel> statistics = userStatisticsRepository.findById(id);
        UserStatisticsModel userStatistics;
        if (statistics.isPresent()) {
             userStatistics = statistics.get();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Статистика пользователя не найдена");
        }
        UserStatisticsResponse response = new UserStatisticsResponse();
        response.setTotalSolves(userStatistics.getTotalSolves());
        response.setLearnedAlgorithms(userStatistics.getLearnedAlgorithms());
        response.setBestSolve(userStatistics.getBestSolve());
        response.setAverageTime(userStatistics.getAverageTime());
        return response;
    }

    /**
     * Получает статистику пользователя с блокировкой для изменения.
     *
     * @param id идентификатор пользователя
     * @return заблокированная сущность статистики
     * @throws ResponseStatusException если статистика не найдена
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public UserStatisticsModel getUserStatisticsForUpdate(Long id) {
        Optional<UserStatisticsModel> statistics = userStatisticsRepository.findByIdForUpdate(id);
        UserStatisticsModel userStatistics;
        if (statistics.isPresent()) {
            userStatistics = statistics.get();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Статистика пользователя не найдена");
        }
        return userStatistics;
    }

    /**
     * Создаёт начальную статистику для нового пользователя.
     *
     * @param user пользователь, для которого создаётся статистика
     */
    @Transactional
    public void createStatistics(UserModel user) {
        UserStatisticsModel statistics = new UserStatisticsModel();
        statistics.setUser(user);
        userStatisticsRepository.save(statistics);
    }

    /**
     * Обновляет статистику после добавления сборки.
     * Увеличивает количество сборок, суммарное время и пересчитывает
     * среднее время. При необходимости обновляет лучший результат.
     *
     * @param statistics статистика пользователя
     * @param timeMs время добавленной сборки в миллисекундах
     */
    public void updateWhenAddSolve(UserStatisticsModel statistics, int timeMs) {
        statistics.setTotalSolves(statistics.getTotalSolves() + 1);
        statistics.setTotalTimeMs(statistics.getTotalTimeMs() + timeMs);
        statistics.setAverageTime((double)statistics.getTotalTimeMs() /
                statistics.getTotalSolves());
        if (statistics.getBestSolve() == null || statistics.getBestSolve() > timeMs) {
            statistics.setBestSolve(timeMs);
        }
    }

    /**
     * Обновляет статистику после удаления сборки.
     * Уменьшает количество сборок и суммарное время, пересчитывает
     * среднее время. Если удалена лучшая сборка, определяет новый рекорд.
     *
     * @param statistics статистика пользователя
     * @param timeMs время удалённой сборки в миллисекундах
     * @param user пользователь, которому принадлежала сборка
     */
    public void updateWhenDeleteSolve(UserStatisticsModel statistics, int timeMs,
                                      UserModel user) {
        statistics.setTotalSolves(statistics.getTotalSolves() - 1);
        statistics.setTotalTimeMs(statistics.getTotalTimeMs() - timeMs);
        if (statistics.getTotalSolves() == 0) {
            statistics.setBestSolve(null);
            statistics.setAverageTime(null);
        } else if (statistics.getBestSolve() == timeMs) {
            Integer bestTime = solveRepository.findBestSolve(user);
            statistics.setBestSolve(bestTime);
            statistics.setAverageTime((double)statistics.getTotalTimeMs() /
                    statistics.getTotalSolves());
        } else {
            statistics.setAverageTime((double)statistics.getTotalTimeMs() /
                    statistics.getTotalSolves());
        }
    }

    /**
     * Увеличивает количество изученных алгоритмов пользователя на единицу.
     *
     * @param statistics статистика пользователя
     */
    public void updateWhenAddAlgorithm(UserStatisticsModel statistics) {
        statistics.setLearnedAlgorithms(statistics.getLearnedAlgorithms() + 1);
    }

    /**
     * Уменьшает количество изученных алгоритмов пользователя на единицу.
     *
     * @param statistics статистика пользователя
     */
    public void updateWhenDeleteAlgorithm(UserStatisticsModel statistics) {
        statistics.setLearnedAlgorithms(statistics.getLearnedAlgorithms() - 1);
    }
}
