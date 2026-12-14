package ru.nsu.mkorovkina.rubiks_cube.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.dto.AuthResponse;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserRequest;
import ru.nsu.mkorovkina.rubiks_cube.model.RefreshTokenModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.security.JwtService;
import ru.nsu.mkorovkina.rubiks_cube.security.RefreshTokenService;

/**
 * Сервис для аутентификации и регистрации пользователей.
 * Обеспечивает проверку учётных данных, регистрацию,
 * создание токенов авторизации и обновление access-токенов
 * с использованием refresh-токенов.
 */
@Service
public class AuthorizationService {
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;
    private final JwtService jwtService;
    private final UserStatisticsService userStatisticsService;
    private final PasswordEncoder passwordEncoder;

    public AuthorizationService(RefreshTokenService refreshTokenService, JwtService jwtService,
                                UserService userService, PasswordEncoder passwordEncoder,
                                UserStatisticsService userStatisticsService) {
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.userStatisticsService = userStatisticsService;
    }

    /**
     * Регистрирует нового пользователя.
     * Создаёт пользователя и его начальную статистику,
     * после чего формирует ответ с токенами авторизации.
     *
     * @param userRequest данные для регистрации
     * @return токены авторизации и данные нового пользователя
     */
    @Transactional
    public AuthResponse registration(UserRequest userRequest) {
        UserModel savedUser = userService.save(userRequest);
        userStatisticsService.createStatistics(savedUser);
        return authResponse(savedUser);
    }

    /**
     * Аутентифицирует пользователя по имени и паролю.
     * Проверяет учётные данные и при успешной проверке
     * выдаёт токены авторизации.
     *
     * @param username имя пользователя
     * @param password пароль от учётной записи
     * @return токены авторизации и данные пользователя
     * @throws ResponseStatusException если учётные данные неверны
     */
    @Transactional
    public AuthResponse login(String username, String password) {
        UserModel user = userService.findByUsername(username);
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверный пароль");
        }
        return authResponse(user);
    }

    /**
     * Обновляет токены авторизации с использованием refresh-токена.
     * Проверяет существование и срок действия refresh-токена,
     * после чего генерирует новый access-токен.
     *
     * @param token refresh-токен
     * @return токены авторизации и данные пользователя
     * @throws ResponseStatusException если возникла ошибка с refresh-токеном
     */
    @Transactional
    public AuthResponse updateAccessToken(String token) {
        RefreshTokenModel refreshToken = refreshTokenService.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Неверный токен"));
        if (refreshTokenService.isExpired(refreshToken)) {
            refreshTokenService.deleteByToken(token);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Срок действия токена истёк");
        }
        UserModel user = refreshToken.getUser();
        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccessToken(jwtService.generateAccessToken(user));
        authResponse.setRefreshToken(token);
        authResponse.setUsername(user.getUsername());
        authResponse.setRole(user.getRole());
        return authResponse;
    }

    /**
     * Завершает сессию пользователя.
     * Отзывает переданный refresh-токен, предотвращая
     * его дальнейшее использование для обновления авторизации.
     *
     * @param token refresh-токен
     */
    @Transactional
    public void logout(String token) {
        refreshTokenService.deleteByToken(token);
    }

    private AuthResponse authResponse(UserModel user) {
        AuthResponse authResponse = new AuthResponse();
        authResponse.setUsername(user.getUsername());
        authResponse.setRole(user.getRole());
        authResponse.setAccessToken(jwtService.generateAccessToken(user));
        authResponse.setRefreshToken(refreshTokenService.saveRefreshToken(user));
        return authResponse;
    }
}
