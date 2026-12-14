package ru.nsu.mkorovkina.rubiks_cube.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.dto.SolveRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.SolveResponse;
import ru.nsu.mkorovkina.rubiks_cube.service.SolveService;

/**
 * REST-контроллер для работы с результатами сборок кубика Рубика.
 * Позволяет сохранять, просматривать и удалять результаты
 * авторизованного пользователя, включая постраничное получение данных.
 */
@RestController
@RequestMapping("/api/solves")
public class SolveController {
    private final SolveService solveService;

    public SolveController(SolveService solveService) {
        this.solveService = solveService;
    }

    /**
     * Сохраняет новый результат сборки текущего пользователя.
     *
     * @param authentication данные авторизованного пользователя
     * @param solveRequest данные новой сборки
     * @return HTTP-ответ с сохранённым результатом
     */
    @PostMapping
    public ResponseEntity<SolveResponse> create(Authentication authentication,
                                                @RequestBody SolveRequest solveRequest) {
        SolveResponse solveResponse =
                solveService.createSolve(authentication.getName(), solveRequest);
        return ResponseEntity.ok(solveResponse);
    }

    /**
     * Возвращает последние 100 сборок текущего пользователя,
     * отсортированные по дате от новых к старым.
     *
     * @param authentication данные авторизованного пользователя
     * @return HTTP-ответ со списком последних сборок
     */
    @GetMapping
    public ResponseEntity<List<SolveResponse>> getUserSolves(Authentication authentication) {
        List<SolveResponse> solves = solveService.getUserSolves(authentication.getName());
        return ResponseEntity.ok(solves);
    }

    /**
     * Возвращает результаты сборок пользователя постранично.
     *
     * @param authentication данные авторизованного пользователя
     * @param page номер страницы
     * @param size количество элементов на странице
     * @return HTTP-ответ со страницей результатов сборок
     * @throws ResponseStatusException если параметры пагинации некорректны
     */
    @GetMapping("/all")
    public ResponseEntity<Page<SolveResponse>> getAllUserSolves(
            Authentication authentication, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Номер страницы не может быть отрицательным");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Размер страницы должен быть от 1 до 100");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<SolveResponse> solves = solveService.getAllUserSolves(authentication.getName(),
                pageable);
        return ResponseEntity.ok(solves);
    }

    /**
     * Возвращает результат сборки текущего пользователя по идентификатору.
     *
     * @param authentication данные авторизованного пользователя
     * @param id идентификатор результата сборки
     * @return HTTP-ответ с найденным результатом
     */
    @GetMapping("/{id}")
    public ResponseEntity<SolveResponse> getSolveById(Authentication authentication,
                                                      @PathVariable Long id) {
        SolveResponse solve = solveService.getSolveById(authentication.getName(), id);
        return ResponseEntity.ok(solve);
    }

    /**
     * Удаляет результат сборки текущего пользователя по идентификатору.
     *
     * @param authentication данные авторизованного пользователя
     * @param id идентификатор удаляемого результата
     * @return HTTP-ответ со статусом 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSolveById(Authentication authentication,
                                                @PathVariable Long id) {
        solveService.deleteSolveById(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
