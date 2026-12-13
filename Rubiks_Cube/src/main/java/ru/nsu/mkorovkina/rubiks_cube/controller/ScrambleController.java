package ru.nsu.mkorovkina.rubiks_cube.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.nsu.mkorovkina.rubiks_cube.dto.ScrambleResponse;
import ru.nsu.mkorovkina.rubiks_cube.service.ScrambleService;

/**
 * REST-контроллер для генерации скрамблов кубика Рубика.
 * Предоставляет последовательности ходов для перемешивания кубика.
 */
@RestController
@RequestMapping("/api/scramble")
public class ScrambleController {
    private final ScrambleService scrambleService;

    public ScrambleController(ScrambleService scrambleService) {
        this.scrambleService = scrambleService;
    }

    /**
     * Генерирует новую последовательность перемешивания кубика Рубика.
     *
     * @return HTTP-ответ со сгенерированным скрамблом
     */
    @GetMapping
    public ResponseEntity<ScrambleResponse> getScramble() {
        return ResponseEntity.ok(scrambleService.getScramble());
    }
}
