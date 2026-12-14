package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.Random;
import org.springframework.stereotype.Component;
import org.worldcubeassociation.tnoodle.scrambles.Puzzle;
import org.worldcubeassociation.tnoodle.scrambles.PuzzleRegistry;

/**
 * Компонент для генерации случайных скрамблов кубика Рубика 3×3×3.
 * Использует библиотеку TNoodle для генерации последовательностей
 * перемешивания в соответствии с алгоритмом WCA Scrambler.
 */
@Component
public class ScrambleGenerator {
    private final Puzzle cube = PuzzleRegistry.THREE.getScrambler();
    private final Random random = new Random();

    /**
     * Генерирует случайную последовательность перемешивания кубика 3×3×3.
     *
     * @return строка со скрамблом в нотации ходов кубика Рубика
     */
    public String generate() {
        return cube.generateWcaScramble(random);
    }
}
