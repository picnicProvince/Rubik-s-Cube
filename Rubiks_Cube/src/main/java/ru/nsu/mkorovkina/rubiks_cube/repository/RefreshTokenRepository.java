package ru.nsu.mkorovkina.rubiks_cube.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.nsu.mkorovkina.rubiks_cube.model.RefreshTokenModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;

/**
 * Репозиторий для работы с refresh-токенами пользователей.
 * Позволяет искать токен, проверять его существование,
 * удалять отдельный токен или все токены пользователя.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenModel, Long> {
    Optional<RefreshTokenModel> findByRefreshToken(String token);

    boolean existsByRefreshToken(String token);

    void deleteByRefreshToken(String token);

    void deleteAllByUser(UserModel user);
}
