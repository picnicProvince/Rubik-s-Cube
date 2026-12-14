package ru.nsu.mkorovkina.rubiks_cube.service;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.nsu.mkorovkina.rubiks_cube.dto.ProfileResponse;
import ru.nsu.mkorovkina.rubiks_cube.dto.ProfileUpdateRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserRequest;
import ru.nsu.mkorovkina.rubiks_cube.dto.UserResponse;
import ru.nsu.mkorovkina.rubiks_cube.model.UserModel;
import ru.nsu.mkorovkina.rubiks_cube.repository.RefreshTokenRepository;
import ru.nsu.mkorovkina.rubiks_cube.repository.SolveRepository;
import ru.nsu.mkorovkina.rubiks_cube.repository.UserRepository;

/**
 * Сервис для управления пользователями.
 * Обеспечивает создание, поиск, удаление и изменение данных пользователей.
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SolveRepository solveRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       RefreshTokenRepository refreshTokenRepository,
                       SolveRepository solveRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.solveRepository = solveRepository;
    }

    /**
     * Возвращает список всех пользователей.
     *
     * @return список пользователей в формате DTO
     */
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Находит пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return найденный пользователь
     * @throws ResponseStatusException если пользователь не найден
     */
    public UserModel findById(Long id) {
        Optional<UserModel> userModel = userRepository.findById(id);
        UserModel user;
        if (userModel.isPresent()) {
            user = userModel.get();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }
        return user;
    }

    /**
     * Находит пользователя по имени.
     *
     * @param username имя пользователя
     * @return найденный пользователь
     * @throws ResponseStatusException если пользователь не найден
     */
    public UserModel findByUsername(String username) {
        Optional<UserModel> userModel = userRepository.findByUsername(username);
        UserModel user;
        if (userModel.isPresent()) {
            user = userModel.get();
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден");
        }
        return user;
    }

    /**
     * Возвращает публичный профиль пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return данные публичного профиля
     */
    public ProfileResponse getById(Long id) {
        UserModel user = findById(id);
        return toProfileResponse(user);
    }

    /**
     * Возвращает данные профиля текущего пользователя.
     *
     * @param username имя пользователя
     * @return данные профиля пользователя
     */
    public UserResponse getMe(String username) {
        UserModel user = findByUsername(username);
        return toResponse(user);
    }

    /**
     * Обновляет данные профиля пользователя.
     * Изменяет только переданные поля имени и электронной почты,
     * предварительно проверяя их уникальность.
     *
     * @param username текущее имя пользователя
     * @param request новые данные профиля
     * @return обновлённые данные пользователя
     * @throws ResponseStatusException если новое имя либо email уже заняты
     */
    @Transactional
    public UserResponse updateProfile(String username, ProfileUpdateRequest request) {
        UserModel user = findByUsername(username);
        String newName = request.getUsername();
        if (newName != null) {
            if (userRepository.existsByUsername(newName)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Это имя уже занято");
            }
            user.setUsername(newName);
        }
        String newEmail = request.getEmail();
        if (newEmail != null) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Этот email уже занят");
            }
            user.setEmail(newEmail);
        }
        return toResponse(user);
    }

    /**
     * Создаёт нового пользователя.
     * Проверяет уникальность имени и электронной почты,
     * хеширует пароль и присваивает роль USER.
     *
     * @param userRequest данные для регистрации
     * @return сохранённая сущность пользователя
     * @throws ResponseStatusException если имя или email уже заняты
     */
    @Transactional
    public UserModel save(UserRequest userRequest) {
        if (userRepository.existsByUsername(userRequest.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Это имя уже занято");
        }
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот email уже занят");
        }
        UserModel user = new UserModel();
        user.setUsername(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        return userRepository.save(user);
    }

    /**
     * Удаляет пользователя по идентификатору.
     * Перед удалением пользователя удаляет связанные refresh-токены и сохранённые сборки.
     *
     * @param id идентификатор удаляемого пользователя
     */
    @Transactional
    public void deleteById(Long id) {
        UserModel user = findById(id);
        refreshTokenRepository.deleteAllByUser(user);
        solveRepository.deleteAllByUser(user);
        userRepository.delete(user);
    }

    private UserResponse toResponse(UserModel user) {
        UserResponse userResponse = new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setName(user.getUsername());
        userResponse.setEmail(user.getEmail());
        userResponse.setRole(user.getRole());
        return userResponse;
    }

    private ProfileResponse toProfileResponse(UserModel user) {
        ProfileResponse profileResponse = new ProfileResponse();
        profileResponse.setId(user.getId());
        profileResponse.setUsername(user.getUsername());
        profileResponse.setRole(user.getRole());
        return profileResponse;
    }
}
