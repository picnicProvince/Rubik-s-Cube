package ru.nsu.mkorovkina.rubiks_cube.service;

import org.springframework.stereotype.Service;
import ru.nsu.mkorovkina.rubiks_cube.dto.ScrambleResponse;

/**
 * Сервис для получения скрамблов кубика Рубика.
 * Использует генератор перемешиваний и формирует DTO
 * для передачи сгенерированного скрамбла клиенту.
 */
@Service
public class ScrambleService {
    private final ScrambleGenerator generator;

    public ScrambleService(ScrambleGenerator generator) {
        this.generator = generator;
    }

    /**
     * Генерирует новый скрамбл кубика Рубика 3×3×3
     * и преобразует его в DTO для ответа клиенту.
     *
     * @return DTO со сгенерированным скрамблом
     */
    public ScrambleResponse getScramble() {
        ScrambleResponse scrambleResponse = new ScrambleResponse();
        scrambleResponse.setScramble(generator.generate());
        return scrambleResponse;
    }
}
