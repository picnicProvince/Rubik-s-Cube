package ru.nsu.mkorovkina.rubiks_cube.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.model.AlgorithmModel;
import ru.nsu.mkorovkina.rubiks_cube.service.AlgorithmService;

/**
 * REST-контроллер для работы с библиотекой алгоритмов CFOP.
 * Позволяет добавлять, получать и удалять алгоритмы,
 * а также выполнять поиск по идентификатору и категории.
 */
@RestController
@RequestMapping("/api/algorithms")
public class AlgorithmController {
    private final AlgorithmService algorithmService;

    public AlgorithmController(AlgorithmService algorithmService) {
        this.algorithmService = algorithmService;
    }

    /**
     * Добавляет новый алгоритм в базу данных.
     *
     * @param algorithm алгоритм для сохранения
     * @return HTTP-ответ с сохранённым алгоритмом
     */
    @PostMapping
    public ResponseEntity<AlgorithmModel> saveAlgorithm(@RequestBody AlgorithmModel algorithm) {
        AlgorithmModel saved = algorithmService.saveAlgorithm(algorithm);
        return ResponseEntity.ok(saved);
    }

    /**
     * Возвращает все алгоритмы из библиотеки.
     *
     * @return HTTP-ответ со списком алгоритмов
     */
    @GetMapping
    public ResponseEntity<List<AlgorithmModel>> getAlgorithms() {
        List<AlgorithmModel> algorithms = algorithmService.getAllAlgorithms();
        return ResponseEntity.ok(algorithms);
    }

    /**
     * Возвращает алгоритм по его идентификатору.
     *
     * @param id идентификатор алгоритма
     * @return HTTP-ответ с найденным алгоритмом
     */
    @GetMapping("/{id}")
    public ResponseEntity<AlgorithmModel> getAlgorithmById(@PathVariable Long id) {
        AlgorithmModel algorithm = algorithmService.getAlgorithmById(id);
        return ResponseEntity.ok(algorithm);
    }

    /**
     * Возвращает алгоритмы указанной категории.
     *
     * @param category категория алгоритмов
     * @return HTTP-ответ со списком алгоритмов данной категории
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<AlgorithmModel>> getAlgorithmByCategory(
            @PathVariable String category) {
        List<AlgorithmModel> algorithms = algorithmService.getAlgorithmByCategory(category);
        return ResponseEntity.ok(algorithms);
    }

    /**
     * Удаляет алгоритм по его идентификатору.
     *
     * @param id идентификатор удаляемого алгоритма
     * @return HTTP-ответ со статусом 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlgorithm(@PathVariable Long id) {
        algorithmService.deleteAlgorithm(id);
        return ResponseEntity.noContent().build();
    }
}
