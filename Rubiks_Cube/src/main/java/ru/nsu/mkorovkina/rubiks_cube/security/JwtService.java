package ru.nsu.mkorovkina.rubiks_cube.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;
import javax.crypto.SecretKey;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;

/**
 * Сервис для генерации и проверки токенов авторизации.
 * Обеспечивает создание JWT access-токенов и случайных refresh-токенов,
 * извлечение данных из JWT и проверку их действительности.
 */
@Service
public class JwtService {
    @Value("${app.jwt.secret}")
    private String secret;
    @Value("${app.jwt.expiration-ms}")
    private long accessExpirationMs;
    @Getter
    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    /**
     * Создаёт секретный ключ для подписи и проверки JWT.
     *
     * @return секретный ключ
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Генерирует JWT access-токен для пользователя.
     *
     * @param user пользователь, для которого создаётся токен
     * @return подписанный JWT access-токен
     */
    public String generateAccessToken(UserModel user) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Генерирует случайный refresh-токен в формате UUID.
     *
     * @return строка с refresh-токеном
     */
    public String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Проверяет подпись JWT и извлекает указанное значение из его содержимого.
     *
     * @param token JWT для обработки
     * @param resolver функция для извлечения значения из Claims
     * @return извлечённое значение
     * @param <T> тип возвращаемого значения
     */
    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }

    /**
     * Извлекает идентификатор пользователя из JWT.
     */
    public Long extractId(String accessToken) {
        return Long.parseLong(extractClaim(accessToken, claims -> claims.getSubject()));
    }

    /**
     * Извлекает роль пользователя из JWT.
     */
    public String extractRole(String accessToken) {
        return extractClaim(accessToken, claims -> claims.get("role", String.class));
    }

    /**
    * Извлекает дату окончания срока действия JWT.
    */
    public Date extractExpiration(String accessToken) {
        return extractClaim(accessToken, claims -> claims.getExpiration());
    }

    /**
     * Проверяет, истёк ли срок действия JWT.
     *
     * @param accessToken JWT access-токен
     * @return true, если срок действия истёк, иначе false
     */
    private boolean isTokenExpired(String accessToken) {
        return extractExpiration(accessToken).before(new Date());
    }

    /**
     * Проверяет действительность JWT для указанного пользователя.
     *
     * @param accessToken JWT access-токен
     * @param user пользователь, которому должен принадлежать токен
     * @return true, если токен действителен для пользователя, иначе false
     */
    public boolean isTokenValid(String accessToken, UserModel user) {
        Long id = extractId(accessToken);
        return id.equals(user.getId()) && !isTokenExpired(accessToken);
    }
}
