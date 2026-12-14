package ru.nsu.mkorovkina.rubiks_cube.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.nsu.mkorovkina.rubiks_cube.model.CompetitionModel;

/**
 * Репозиторий для работы с соревнованиями.
 * Позволяет получать предстоящие соревнования по стране или без фильтрации,
 * сортировать их по дате и удалять соревнования, отсутствующие в заданном списке.
 */
public interface CompetitionRepository extends JpaRepository<CompetitionModel, String> {
    List<CompetitionModel> findByCountryAndFromGreaterThanEqualOrderByFromAsc(
            String country, LocalDate today);

    List<CompetitionModel> findByFromGreaterThanEqualOrderByFromAsc(LocalDate today);

    @Modifying
    @Query("DELETE FROM CompetitionModel c WHERE c.id NOT IN :ids")
    void deleteByIdNotIn(@Param("ids") Collection<String> ids);
}
