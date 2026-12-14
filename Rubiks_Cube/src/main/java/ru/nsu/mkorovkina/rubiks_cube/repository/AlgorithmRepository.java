package ru.nsu.mkorovkina.rubiks_cube.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.nsu.mkorovkina.rubiks_cube.model.AlgorithmModel;

/**
 * Репозиторий для работы с алгоритмами сборки кубика Рубика.
 * Позволяет искать алгоритмы по категории и удалять связи
 * алгоритма с пользователями.
 */
public interface AlgorithmRepository extends JpaRepository<AlgorithmModel, Long> {
    List<AlgorithmModel> findByCategory(String category);

    @Modifying
    @Query(value = "DELETE FROM user_algorithms WHERE algorithm_id = :id", nativeQuery = true)
    void deleteUserAlgorithmLinks(@Param("id") Long id);
}
