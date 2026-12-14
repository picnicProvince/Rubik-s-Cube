package ru.nsu.mkorovkina.rubiks_cube.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.dto.AuthResponse;
import ru.nsu.mkorovkina.rubiks_cube.dto.LoginRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.UpdateRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserRequest;
import ru.nsu.mkorovkina.rubiks_cube.service.AuthorizationService;

/**
 * REST-контроллер для регистрации и авторизации пользователей.
 * Обеспечивает вход в систему, обновление токенов доступа
 * и выход из учётной записи.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthorizationController {
    private final AuthorizationService authorizationService;

    public AuthorizationController(AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    /**
     * Регистрирует нового пользователя.
     *
     * @param user данные для регистрации
     * @return HTTP-ответ с информацией о пользователе и токенами
     */
    @PostMapping("/registration")
    public ResponseEntity<AuthResponse>  registration(@RequestBody UserRequest user) {
        AuthResponse response = authorizationService.registration(user);
        return ResponseEntity.ok(response);
    }

    /**
     * Авторизует пользователя по имени и паролю.
     *
     * @param request учётные данные пользователя
     * @return HTTP-ответ с информацией о пользователе и токенами
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse>  login(@RequestBody LoginRequest request) {
        AuthResponse response =
                authorizationService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(response);
    }

    /**
     * Обновляет токен доступа с помощью refresh-токена.
     *
     * @param request запрос с refresh-токеном
     * @return HTTP-ответ с обновлёнными данными авторизации
     */
    @PostMapping("/update")
    public ResponseEntity<AuthResponse>  update(@RequestBody UpdateRequest request) {
        AuthResponse response = authorizationService.updateAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }

    /**
     * Выполняет выход пользователя из системы, удаляя указанный refresh-токен.
     *
     * @param request запрос с refresh-токеном
     * @return HTTP-ответ со статусом 204 No Content
     */
    @PostMapping("/logout")
    public ResponseEntity<Void>  logout(@RequestBody UpdateRequest request) {
        authorizationService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }
}
