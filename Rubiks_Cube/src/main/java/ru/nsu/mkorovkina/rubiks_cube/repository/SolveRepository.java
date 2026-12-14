package ru.nsu.mkorovkina.rubiks_cube.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.nsu.mkorovkina.rubiks_cube.model.SolveModel;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;

/**
 * Репозиторий для работы с результатами сборок кубика Рубика.
 * Позволяет получать последние сборки пользователя, выполнять постраничный поиск,
 * находить и удалять результаты пользователя, а также определять лучшее время сборки.
 */
public interface SolveRepository extends JpaRepository<SolveModel, Long> {
    List<SolveModel> findTop100ByUserOrderByBuildDateDesc(UserModel user);

    Page<SolveModel> findByUserOrderByBuildDateDesc(UserModel user, Pageable pageable);

    Optional<SolveModel> findByIdAndUser(Long id, UserModel user);

    void deleteAllByUser(UserModel user);

    @Query("SELECT MIN(s.timeMs) FROM SolveModel s WHERE s.user = :user")
    Integer findBestSolve(@Param("user") UserModel user);
}
