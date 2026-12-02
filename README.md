# Книгарня — Spring Boot backend

Навчальний проєкт інтернет-магазину книг на Spring Boot 3.4.x / Java 21.

## Архітектура

Багатошарова архітектура з інтерфейсами на межах шарів:

```
domain/        — доменна модель (Book)
repository/    — інтерфейс + in-memory реалізація
service/       — бізнес-логіка + маппер
web/           — REST-контролер, DTO та GlobalExceptionHandler
config/        — сидер початкових даних
exception/     — власні винятки
```

## Ендпоінти

| Метод  | URL                            | Опис                      | Код |
|--------|-------------------------------|---------------------------|-----|
| GET    | `/api/books`                  | Перелік усіх книг         | 200 |
| GET    | `/api/books?genre=Поезія`     | Фільтр за жанром          | 200 |
| GET    | `/api/books/{id}`             | Одна книга (деталі)       | 200 |
| POST   | `/api/books`                  | Створити нову книгу       | 201 |
| PUT    | `/api/books/{id}`             | Оновити книгу             | 200 |
| DELETE | `/api/books/{id}`             | Видалити книгу            | 204 |

## Обробка помилок

Усі помилки API повертаються в єдиному форматі `ErrorResponse` через `GlobalExceptionHandler` (`@RestControllerAdvice`):
- `404 Not Found` — якщо книгу за `id` не знайдено (`BookNotFoundException`).
- `400 Bad Request` — якщо тіло запиту не пройшло Bean Validation (`@Valid`), із переліком проблем у полі `details`.

## Тестування

Запуск усіх тестів (під Java 21):

```bash
./mvnw.cmd test
```

### Покриті сценарії
- **Модульні тести сервісу (`BookServiceImplTest`, Mockito)**:
  - `findAll` без жанру, з порожнім жанром та з фільтром за жанром;
  - `findById` для існуючої та відсутньої книги (`BookNotFoundException`);
  - `create` (призначення `id`), `update` (збереження `id` або 404 без виклику `save`), `delete` (успіх або 404).
- **Модульні тести маппера (`BookMapperTest`)**:
  - `toCard`, `toDetail`, `toDomain` (перевірка, що `id` не встановлюється з `BookRequest`).
- **Інтеграційні тести контролера (`BookControllerTest`, `@WebMvcTest` + `MockMvc`)**:
  - `GET /api/books` та фільтр `?genre=...`;
  - `GET /api/books/{id}` → `200` та `404` із JSON-тілом `ErrorResponse`;
  - `POST /api/books` → `201` та `400` з перевіркою масиву `details`;
  - `PUT /api/books/{id}` → `200`, `400`, `404`;
  - `DELETE /api/books/{id}` → `204`, `404`.
- **Наскрізний тест API (`BookApiIntegrationTest`, `@SpringBootTest`)**:
  - повний цикл CRUD, фільтр за жанром без урахування регістру, реальна валідація `400` та `404`.

### Що залишилось непокритим (і чому)
- **Окремий unit-тест `InMemoryBookRepository`** та **`BookSeeder`** — не виділялись окремо, оскільки на цьому етапі сховище тимчасове (in-memory) і буде замінено на PostgreSQL / Spring Data JPA, а базова поведінка перевіряється через `BookApiIntegrationTest`.
- **Пограничні HTTP-помилки** (некоректний JSON / невірний тип `id` у шляху) — відкладено, бо в ПЗ 1.5 фокус зроблено на `404` та помилках `@Valid` (`400`).

## Запуск

```bash
./mvnw.cmd spring-boot:run
```

Або запустіть клас `BookstoreApplication` у IntelliJ IDEA.

## Перевірка

Приклади curl-запитів — у файлі [requests.md](requests.md).
