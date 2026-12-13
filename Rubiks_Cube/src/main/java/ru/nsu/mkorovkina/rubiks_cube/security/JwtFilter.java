package ru.nsu.mkorovkina.rubiks_cube.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.service.UserService;

/**
 * Фильтр для аутентификации пользователей с помощью JWT.
 * Извлекает access-токен из заголовка Authorization,
 * проверяет его действительность и загружает пользователя по ID.
 * При успешной проверке сохраняет данные аутентификации в SecurityContext.
 */
@Slf4j
public class JwtFilter extends OncePerRequestFilter {
    private static final String AUTHENTICATION_TYPE = "Bearer ";
    private final JwtService jwtService;
    private final UserService userService;

    public JwtFilter(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    /**
     * Проверяет JWT в заголовке Authorization текущего HTTP-запроса.
     * При успешной проверке загружает пользователя и устанавливает
     * его Authentication в SecurityContext.
     *
     * @param request HTTP-запрос
     * @param response HTTP-ответ
     * @param filterChain цепочка фильтров
     * @throws ServletException при ошибке обработки запроса
     * @throws IOException при ошибке ввода-вывода
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final Long id;
        if (authHeader == null || !authHeader.startsWith(AUTHENTICATION_TYPE)) {
            filterChain.doFilter(request, response);
            return;
        }
        jwt = authHeader.substring(AUTHENTICATION_TYPE.length());
        try {
            id = jwtService.extractId(jwt);
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserModel user = userService.findById(id);
                if (jwtService.isTokenValid(jwt, user)) {
                    List<SimpleGrantedAuthority> authorities = List.of(
                            new SimpleGrantedAuthority("ROLE_" + user.getRole())
                    );
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    user.getUsername(),
                                    null,
                                    authorities
                            );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (JwtException | NumberFormatException e) {
            log.debug("Недействительный JWT: {}", e.getMessage());
        } catch (ResponseStatusException e) {
            log.debug("Пользователь не найден при проверке JWT: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}
