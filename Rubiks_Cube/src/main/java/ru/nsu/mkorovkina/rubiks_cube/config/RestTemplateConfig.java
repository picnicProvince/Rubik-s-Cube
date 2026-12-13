package ru.nsu.mkorovkina.rubiks_cube.config;

import java.time.Duration;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Конфигурация HTTP-клиента для выполнения запросов к внешним сервисам.
 * Создаёт RestTemplate с ограничениями времени подключения и ожидания ответа.
 * Также включает выполнение задач по расписанию.
 */
@Configuration
@EnableScheduling
public class RestTemplateConfig {
    /**
     * Создаёт и настраивает RestTemplate для HTTP-запросов.
     * Устанавливает тайм-аут подключения 10 секунд
     * и тайм-аут ожидания ответа 30 секунд.
     *
     * @param builder построитель HTTP-клиента RestTemplate
     * @return настроенный экземпляр RestTemplate
     */
    @Bean
    public org.springframework.web.client.RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofSeconds(30))
                .build();
    }
}
