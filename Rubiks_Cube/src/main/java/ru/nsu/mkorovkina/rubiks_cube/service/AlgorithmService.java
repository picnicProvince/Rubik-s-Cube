package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.model.AlgorithmModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.AlgorithmRepository;

/**
 * Сервис для управления библиотекой алгоритмов CFOP сборки кубика Рубика.
 * Обеспечивает создание, поиск, получение и удаление алгоритмов,
 * а также фильтрацию по категориям F2L, OLL и PLL.
 */
@Service
public class AlgorithmService {
    private final AlgorithmRepository algorithmRepository;

    public AlgorithmService(AlgorithmRepository algorithmRepository) {
        this.algorithmRepository = algorithmRepository;
    }

    /**
     * Сохраняет алгоритм в базе данных.
     *
     * @param algorithm алгоритм для сохранения
     * @return сохранённый алгоритм
     */
    @Transactional
    public AlgorithmModel saveAlgorithm(AlgorithmModel algorithm) {
        return algorithmRepository.save(algorithm);
    }

    /**
     * Возвращает все алгоритмы из библиотеки.
     *
     * @return список алгоритмов
     */
    public List<AlgorithmModel> getAllAlgorithms() {
        return algorithmRepository.findAll();
    }

    /**
     * Находит алгоритм по идентификатору.
     *
     * @param id идентификатор алгоритма
     * @return найденный алгоритм
     * @throws ResponseStatusException если алгоритм не найден
     */
    public AlgorithmModel getAlgorithmById(Long id) {
        Optional<AlgorithmModel> algorithm = algorithmRepository.findById(id);
        if (algorithm.isPresent()) {
            return algorithm.get();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Алгоритм не найден");
        }
    }

    /**
     * Возвращает алгоритмы указанной категории.
     *
     * @param category категория алгоритмов, например F2L, OLL или PLL
     * @return список алгоритмов выбранной категории
     */
    public List<AlgorithmModel> getAlgorithmByCategory(String category) {
        return algorithmRepository.findByCategory(category);
    }

    /**
     * Удаляет алгоритм из базы данных.
     *
     * @param id идентификатор удаляемого алгоритма
     */
    @Transactional
    public void deleteAlgorithm(Long id) {
        AlgorithmModel algorithm = getAlgorithmById(id);
        algorithmRepository.deleteUserAlgorithmLinks(id);
        algorithmRepository.delete(algorithm);
    }
}
