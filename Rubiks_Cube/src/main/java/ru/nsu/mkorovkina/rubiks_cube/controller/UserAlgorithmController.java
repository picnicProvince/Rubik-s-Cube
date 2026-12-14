package ru.nsu.mkorovkina.rubiks_cube.controller;

import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.model.AlgorithmModel;
import ru.nsu.mkorovkina.rubiks_cube.service.UserAlgorithmService;

/**
 * REST-контроллер для управления изученными алгоритмами пользователя.
 * Позволяет просматривать список изученных алгоритмов,
 * добавлять новые и удалять ранее добавленные.
 */
@RestController
@RequestMapping("/api/user-algorithms")
public class UserAlgorithmController {
    private final UserAlgorithmService userAlgorithmService;

    public UserAlgorithmController(UserAlgorithmService userAlgorithmService) {
        this.userAlgorithmService = userAlgorithmService;
    }

    /**
     * Возвращает изученные алгоритмы текущего пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @return HTTP-ответ с множеством изученных алгоритмов
     */
    @GetMapping
    public ResponseEntity<Set<AlgorithmModel>> getUserAlgorithms(Authentication authentication) {
        Set<AlgorithmModel> learnedAlgorithms = userAlgorithmService.getUserAlgorithms(
                authentication.getName());
        return ResponseEntity.ok(learnedAlgorithms);
    }

    /**
     * Добавляет алгоритм в список изученных алгоритмов пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @param id идентификатор алгоритма
     * @return HTTP-ответ с добавленным алгоритмом
     */
    @PostMapping("/{id}")
    public ResponseEntity<AlgorithmModel> addUserAlgorithm(Authentication authentication,
                                                           @PathVariable Long id) {
        AlgorithmModel algorithm =
                userAlgorithmService.addUserAlgorithm(authentication.getName(), id);
        return ResponseEntity.ok(algorithm);
    }

    /**
     * Удаляет алгоритм из списка изученных алгоритмов пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @param id идентификатор алгоритма
     * @return HTTP-ответ со статусом 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserAlgorithm(Authentication authentication,
                                                    @PathVariable Long id) {
        userAlgorithmService.deleteUserAlgorithm(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
