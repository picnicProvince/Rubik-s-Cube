package ru.nsu.mkorovkina.rubiks_cube.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.dto.ProfileResponse;
import ru.nsu.mkorovkina.rubiks_cube.dto.ProfileUpdateRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserResponse;
import ru.nsu.mkorovkina.rubiks_cube.service.UserService;

/**
 * REST-контроллер для управления пользователями и их профилями.
 * Предоставляет методы получения информации о пользователях,
 * просмотра и изменения собственного профиля, а также удаления пользователей.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Возвращает список всех пользователей.
     *
     * @return HTTP-ответ со списком пользователей
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        List<UserResponse> users = userService.findAll();
        return ResponseEntity.ok(users);
    }

    /**
     * Возвращает публичный профиль пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return HTTP-ответ с информацией о профиле
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> getById(@PathVariable Long id) {
        ProfileResponse user = userService.getById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Возвращает информацию о текущем авторизованном пользователе.
     *
     * @param authentication данные авторизованного пользователя
     * @return HTTP-ответ с информацией о текущем пользователе
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(Authentication authentication) {
        UserResponse user = userService.getMe(authentication.getName());
        return ResponseEntity.ok(user);
    }

    /**
     * Обновляет данные профиля текущего пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @param request новые значения полей профиля
     * @return HTTP-ответ с обновлённой информацией о пользователе
     */
    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(Authentication authentication,
                                                      @RequestBody ProfileUpdateRequest request) {
        UserResponse user = userService.updateProfile(authentication.getName(), request);
        return ResponseEntity.ok(user);
    }

    /**
     * Удаляет пользователя по его идентификатору.
     *
     * @param id идентификатор удаляемого пользователя
     * @return HTTP-ответ со статусом 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
