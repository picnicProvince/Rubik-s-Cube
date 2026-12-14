package ru.nsu.mkorovkina.rubiks_cube.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserStatisticsResponse;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.service.UserService;
import ru.nsu.mkorovkina.rubiks_cube.service.UserStatisticsService;

/**
 * REST-контроллер для получения статистики пользователей.
 * Позволяет просматривать статистику текущего пользователя
 * и получать статистику других пользователей по идентификатору.
 */
@RestController
@RequestMapping("/api/statistics")
public class UserStatisticsController {
    private final UserService userService;
    private final UserStatisticsService userStatisticsService;

    public UserStatisticsController(UserService userService,
                                    UserStatisticsService userStatisticsService) {
        this.userService = userService;
        this.userStatisticsService = userStatisticsService;
    }

    /**
     * Возвращает статистику текущего авторизованного пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @return HTTP-ответ со статистикой текущего пользователя
     */
    @GetMapping("/me")
    public ResponseEntity<UserStatisticsResponse> getMyStatistics(Authentication authentication) {
        UserModel user = userService.findByUsername(authentication.getName());
        UserStatisticsResponse response = userStatisticsService.getUserStatistics(user.getId());
        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает статистику пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return HTTP-ответ со статистикой указанного пользователя
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserStatisticsResponse> getUserStatistics(@PathVariable Long id) {
        UserStatisticsResponse response = userStatisticsService.getUserStatistics(id);
        return ResponseEntity.ok(response);
    }
}
