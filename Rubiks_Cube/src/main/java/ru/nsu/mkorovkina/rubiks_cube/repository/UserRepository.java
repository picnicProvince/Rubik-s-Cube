package ru.nsu.mkorovkina.rubiks_cube.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;

/**
 * Репозиторий для работы с пользователями.
 * Позволяет находить пользователя по имени и проверять
 * существование пользователей с заданным именем или электронной почтой.
 */
public interface UserRepository extends JpaRepository<UserModel, Long> {
    Optional<UserModel> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
