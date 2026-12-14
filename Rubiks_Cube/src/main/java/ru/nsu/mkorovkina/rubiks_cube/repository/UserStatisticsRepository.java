package ru.nsu.mkorovkina.rubiks_cube.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.nsu.mkorovkina.rubiks_cube.model.UserStatisticsModel;

/**
 * Репозиторий для работы со статистикой пользователей.
 * Позволяет получать статистику по идентификатору пользователя
 * с блокировкой записи для безопасного обновления данных.
 */
public interface UserStatisticsRepository extends JpaRepository<UserStatisticsModel, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM UserStatisticsModel s WHERE s.id = :id")
    Optional<UserStatisticsModel> findByIdForUpdate(@Param("id") Long id);
}
