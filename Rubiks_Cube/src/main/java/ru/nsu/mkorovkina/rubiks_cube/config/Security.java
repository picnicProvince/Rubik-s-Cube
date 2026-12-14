package ru.nsu.mkorovkina.rubiks_cube.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ru.nsu.mkorovkina.rubiks_cube.security.JwtFilter;
import ru.nsu.mkorovkina.rubiks_cube.security.JwtService;
import ru.nsu.mkorovkina.rubiks_cube.service.UserService;

/**
 * Конфигурация безопасности приложения.
 * Настраивает шифрование паролей, проверку JWT-токенов,
 * правила доступа к HTTP-запросам и работу без серверных сессий.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class Security {
    /**
     * Создаёт компонент для хеширования и проверки паролей с использованием алгоритма BCrypt.
     *
     * @return экземпляр PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Создаёт фильтр для проверки JWT-токенов в HTTP-запросах.
     *
     * @param jwtService сервис для работы с JWT-токенами
     * @param userService сервис для получения данных пользователей
     * @return настроенный JWT-фильтр
     */
    @Bean
    public JwtFilter jwtFilter(JwtService jwtService, UserService userService) {
        return new JwtFilter(jwtService, userService);
    }

    /**
     * Отключает автоматическую регистрацию JWT-фильтра,
     * чтобы он выполнялся только в Spring Security.
     *
     * @param jwtFilter JWT-фильтр для регистрации
     * @return настройки регистрации фильтра
     */
    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {
        FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(jwtFilter);
        registration.setEnabled(false);
        return registration;
    }

    /**
     * Настраивает безопасность приложения.
     * Разрешает доступ к авторизации без токена, а для остальных запросов требует JWT.
     *
     * @param http настройки HTTP-безопасности
     * @param jwtFilter фильтр проверки JWT
     * @return настроенная цепочка фильтров
     * @throws Exception при ошибке настройки
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
