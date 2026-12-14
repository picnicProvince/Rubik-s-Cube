package ru.nsu.mkorovkina.rubiks_cube.exception;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Глобальный обработчик исключений REST API.
 * Перехватывает исключения, возникающие при обработке HTTP-запросов,
 * и формирует ответы с информацией об ошибках.
 */
@RestControllerAdvice
public class Handler {
    /**
     * Обрабатывает исключения типа ResponseStatusException.
     * Формирует ответ ProblemDetail с HTTP-статусом
     * и описанием причины возникновения ошибки.
     *
     * @param e исключение, содержащее HTTP-статус и причину ошибки
     * @return объект ProblemDetail с информацией об ошибке
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleResponseStatus(ResponseStatusException e) {
        ProblemDetail problem = ProblemDetail.forStatus(e.getStatusCode());
        problem.setDetail(e.getReason());
        return problem;
    }
}
