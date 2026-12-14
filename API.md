# API для клиента

### Алгоритмы

**/api/algorithms** управление алгоритмами CFOP базы данных.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `POST` | `/api/algorithms` | `AlgorithmModel` | `AlgorithmModel` | Добавить алгоритм |
| `GET` | `/api/algorithms` | `-` | `List<AlgorithmModel>` | Получить все алгоритмы |
| `GET` | `/api/algorithms/{id}` | `Long id` | `AlgorithmModel` | Получить алгоритм по id |
| `GET` | `/api/algorithms/category/{category}` | `String category` | `List<AlgorithmModel>` | Получить алгоритмы указанной категории |
| `DELETE` | `/api/algorithms/{id}` | `Long id` | `204 No Content` | Удалить алгоритм |

**DTO**

| DTO | Поля |
|---|---|
| `AlgorithmModel` | `Long id`, `String name`, `String category`, `String moves`, `String description`, `String imageUrl` |

### Авторизация

**/api/auth** регистрация и авторизация пользователей, управление токенами.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `POST` | `/api/auth/registration` | `UserRequest` | `AuthResponse` | Регистрация |
| `POST` | `/api/auth/login` | `LoginRequest` | `AuthResponse` | Вход в систему |
| `POST` | `/api/auth/update` | `UpdateRequest` | `AuthResponse` | Обновление access-токена |
| `POST` | `/api/auth/logout` | `UpdateRequest` | `204 No Content` | Выход из системы |

**DTO**

| DTO | Поля |
|---|---|
| `UserRequest` | `String name`, `String email`, ` String password` |
| `LoginRequest` | `String username`, `String password` |
| `UpdateRequest` | `String refreshToken` |
| `AuthResponse` | `String username`, `String role`, `String accessToken`, `String refreshToken` |

### Скрамблы

**/api/scramble** генерация скрамблов.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `GET` | `/api/scramble` | `-` | `ScrambleResponse` | Получить скрамбл |

**DTO**

| DTO | Поля |
|---|---|
| `ScrambleResponse` | `String scramble` |

### Сборки

**/api/solves** управление сборками пользователей.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `POST` | `/api/solves` | `SolveRequest` | `SolveResponse` | Сохранить сборку |
| `GET` | `/api/solves` | `-` | `List<SolveResponse>` | Получить последние 100 сборок пользователя |
| `GET` | `/api/solves/all` | `int page` необязательный параметр, `int size` необязательный параметр | `Page<SolveResponse>` | Получить страницу сборок пользователя |
| `GET` | `/api/solves/{id}` | `Long id` | `SolveResponse` | Получить сборку пользователя по id |
| `DELETE` | `/api/solves/{id}` | `Long id` | `204 No Content` | Удалить сборку по id |

**DTO**

| DTO | Поля |
|---|---|
| `SolveRequest` | `String scramble`, `String moves`, `Integer timeMs`, `Instant buildDate` |
| `SolveResponse` | `Long id`, `String scramble`, `String moves`, `Integer timeMs`, `Instant buildDate` |

### Изученные алгоритмы

**/api/user-algorithms** управление изученными алгоритмами пользователя.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `GET` | `/api/user-algorithms` | `-` | `Set<AlgorithmModel>` | Получить изученные алгоритмы пользователя |
| `POST` | `/api/user-algorithms/{id}` | `Long id` | `AlgorithmModel` | Добавить алгоритм в изученные |
| `DELETE` | `/api/user-algorithms/{id}` | `Long id` | `204 No Content` | Удалить алгоритм из изученных |

**DTO**

| DTO | Поля |
|---|---|
| `AlgorithmModel` | `Long id`, `String name`, `String category`, `String moves`, `String description`, `String imageUrl` |

### Пользователи

**/api/users** управление пользователями и их профилями.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `GET` | `/api/users` | `-` | `List<UserResponse>` | Получить список всех пользователей |
| `GET` | `/api/users/{id}` | `Long id` | `ProfileResponse` | Получить профиль пользователя по id |
| `GET` | `/api/users/me` | `-` | `UserResponse` | Получить информацию о текущем пользователе |
| `PATCH` | `/api/users/me` | `ProfileUpdateRequest` | `UserResponse` | Редактировать данные профиля |
| `DELETE` | `/api/users/{id}` | `Long id` | `204 No Content` | Удалить пользователя по id |

**DTO**

| DTO | Поля |
|---|---|
| `ProfileUpdateRequest` | `String username`, `String email` |
| `UserResponse` | `Long id`, `String name`, `String email`, `String role` |
| `ProfileResponse` | `Long id`, `String username`, `String role` |

### Статистика

**/api/statistics** управление статистикой пользователя.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `GET` | `/api/statistics/me` | `-` | `UserStatisticsResponse` | Получить статистику текущего пользователя |
| `GET` | `/api/statistics/{id}` | `Long id` | `UserStatisticsResponse` | Получить статистику пользователя по id |

**DTO**

| DTO | Поля |
|---|---|
| `UserStatisticsResponse` | `long totalSolves`, `long learnedAlgorithms`, `Integer bestSolve`, `Double averageTime` |

### Соревнования

**/api/competitions** управление соревнованиями.

**API**

| Метод | Эндпоинт | Принимает | Возвращает | Назначение |
|---|---|---|---|---|
| `GET` | `/api/competitions/upcoming` | `String country`  необязательный параметр | `List<CompetitionModel>` | Получить список всех предстоящих соревнований с возможным фильтром по стране |

**DTO**

| DTO | Поля |
|---|---|
| `CompetitionModel` | `String id`, `String name`, `String city`, `String country`, `LocalDate from`, `LocalDate till` |
