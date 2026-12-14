package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsu.mkorovkina.rubiks_cube.model.AlgorithmModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserStatisticsModel;

/**
 * Сервис для управления изученными алгоритмами пользователей.
 * Обеспечивает добавление и удаление алгоритмов из списка
 * изученных, получение этого списка и обновление
 * соответствующей статистики пользователя.
 */
@Service
public class UserAlgorithmService {
    private final UserService userService;
    private final AlgorithmService algorithmService;
    private final UserStatisticsService userStatisticsService;

    public UserAlgorithmService(UserService userService, AlgorithmService algorithmService,
                                UserStatisticsService userStatisticsService) {
        this.userService = userService;
        this.algorithmService = algorithmService;
        this.userStatisticsService = userStatisticsService;
    }

    /**
     * Добавляет алгоритм в список изученных пользователем.
     * При успешном добавлении увеличивает соответствующий показатель статистики.
     *
     * @param username имя пользователя
     * @param id идентификатор алгоритма
     * @return добавленный алгоритм
     */
    @Transactional
    public AlgorithmModel addUserAlgorithm(String username, Long id) {
        UserModel user = userService.findByUsername(username);
        UserStatisticsModel statistics =
                userStatisticsService.getUserStatisticsForUpdate(user.getId());
        AlgorithmModel algorithm = algorithmService.getAlgorithmById(id);
        if (user.getLearnedAlgorithms().add(algorithm)) {
            userStatisticsService.updateWhenAddAlgorithm(statistics);
        }
        return algorithm;
    }

    /**
     * Возвращает множество алгоритмов, изученных пользователем.
     *
     * @param username имя пользователя
     * @return множество изученных алгоритмов
     */
    public Set<AlgorithmModel> getUserAlgorithms(String username) {
        UserModel user = userService.findByUsername(username);
        return new HashSet<>(user.getLearnedAlgorithms());
    }

    /**
     * Удаляет алгоритм из списка изученных пользователем.
     * При успешном удалении уменьшает соответствующий показатель статистики.
     *
     * @param username имя пользователя
     * @param id идентификатор алгоритма
     */
    @Transactional
    public void deleteUserAlgorithm(String username, Long id) {
        UserModel user = userService.findByUsername(username);
        UserStatisticsModel statistics =
                userStatisticsService.getUserStatisticsForUpdate(user.getId());
        AlgorithmModel algorithm = algorithmService.getAlgorithmById(id);
        if (user.getLearnedAlgorithms().remove(algorithm)) {
            userStatisticsService.updateWhenDeleteAlgorithm(statistics);
        }
    }
}
