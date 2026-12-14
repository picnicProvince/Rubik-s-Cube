package ru.nsu.mkorovkina.rubiks_cube.security;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nsu.mkorovkina.rubiks_cube.model.RefreshTokenModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.RefreshTokenRepository;

/**
 * Сервис для управления refresh-токенами пользователей.
 * Обеспечивает создание, сохранение, поиск, проверку срока действия
 * и удаление refresh-токенов.
 */
@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    /**
     * Генерирует новый refresh-токен и сохраняет его в базе данных.
     * Привязывает токен к пользователю и устанавливает срок действия
     * на основе настроек JWT.
     *
     * @param user пользователь, для которого создаётся токен
     * @return строковое значение созданного refresh-токена
     */
    @Transactional
    public String saveRefreshToken(UserModel user) {
        String token = jwtService.generateRefreshToken();
        RefreshTokenModel refreshToken = new RefreshTokenModel();
        refreshToken.setRefreshToken(token);
        refreshToken.setUser(user);
        refreshToken.setExpiration(LocalDateTime.now()
                .plusNanos(jwtService.getRefreshExpirationMs() * 1_000_000));
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    /**
     * Ищет refresh-токен в базе данных по его строковому значению.
     *
     * @param token строковое значение refresh-токена
     * @return Optional с найденным токеном или пустой Optional, если токен отсутствует
     */
    public Optional<RefreshTokenModel> findByToken(String token) {
        return refreshTokenRepository.findByRefreshToken(token);
    }

    /**
     * Проверяет, истёк ли срок действия refresh-токена.
     *
     * @param token refresh-токен для проверки
     * @return true, если срок действия истёк, иначе false
     */
    public boolean isExpired(RefreshTokenModel token) {
        return token.getExpiration().isBefore(LocalDateTime.now());
    }

    /**
     * Удаляет refresh-токен из базы данных по его строковому значению.
     *
     * @param token строковое значение удаляемого refresh-токена
     * @throws IllegalArgumentException если токен не найден
     */
    @Transactional
    public void deleteByToken(String token) {
        if (refreshTokenRepository.existsByRefreshToken(token)) {
            refreshTokenRepository.deleteByRefreshToken(token);
        } else {
            throw new IllegalArgumentException("Токен не найден");
        }
    }
}
