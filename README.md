# NoteManager — приложение для заметок

![Java](https://img.shields.io/badge/Java-21-red)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)
![Docker](https://img.shields.io/badge/Docker-blue)
![Maven](https://img.shields.io/badge/Maven-red)

## Описание

REST API на Java Spring Boot и PostgreSQL для создания и организации заметок. Каждый пользователь видит только свои заметки и теги.

---

## Функции

- Регистрация и вход, авторизация по JWT-токену
- Создание, редактирование и удаление заметок
- Теги с выбором цвета (hex, например `#FF5733`)
- Избранные заметки
- Поиск по заголовку и тексту, фильтр по тегу
- Понятные коды ответов при ошибках (400, 401, 404, 409)
- Docker-контейнеризация

---

## Технологии

**Бэкенд**
- Java 21
- Spring Boot 4.0
- Spring Data JPA, Spring Security (JWT)
- Swagger/OpenAPI
- PostgreSQL 15
- Docker & Docker Compose
- Maven

---

## Установка и запуск

```bash
git clone https://github.com/drji-dev/Note-Task-Manager.git
cd Note-Task-Manager
```

### Генерация JWT-ключа

Ключ должен быть не короче 32 байт, иначе вход не заработает. Сгенерируйте его командой:

```bash
openssl rand -base64 48
```

Результат вставьте в `JWT_SECRET` в файле `.env` (см. ниже).

### Быстрый старт (Docker Compose)

**Требования:** Java 21, Docker и Docker Compose

1. Создайте файл `.env` в корне проекта **до** запуска:

```env
DOCKER_DB_URL=jdbc:postgresql://noteapp-postgres:5432/your_DB_name
DOCKER_DB_NAME=your_DB_name
DOCKER_DB_USERNAME=your_DB_username
DOCKER_DB_PASSWORD=your_DB_password
JWT_SECRET=вставьте_сюда_сгенерированный_ключ
# 1 day in milliseconds
JWT_LIFE_TIME=86400000
```

В `DOCKER_DB_URL` хост должен быть `noteapp-postgres` (имя контейнера в `docker-compose.yml`), а имя базы в конце совпадать с `DOCKER_DB_NAME`.

2. Соберите jar и запустите контейнеры:

```bash
./mvnw clean package -DskipTests
docker-compose up --build
```

Приложение будет доступно по адресу: http://localhost:8080

Таблицы в базе создаются автоматически. Данные хранятся в Docker-томе и сохраняются между перезапусками. Чтобы удалить их вместе с контейнерами, выполните `docker-compose down -v`.

### Запуск без Docker

**Требования:** Java 21, PostgreSQL 15 или новее

1. Создайте базу данных и пользователя в PostgreSQL:

```sql
CREATE USER your_username WITH PASSWORD 'your_password';
CREATE DATABASE your_db_name OWNER your_username;
```

2. Создайте файл `.env` в корне проекта (или добавьте строки к существующему):

```env
LOCAL_DB_URL=jdbc:postgresql://localhost:5432/your_db_name
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=вставьте_сюда_сгенерированный_ключ
# 1 day in milliseconds
JWT_LIFE_TIME=86400000
```

3. Запустите приложение:

```bash
./mvnw spring-boot:run
```

---

## REST API

### Авторизация

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/signup` | Создать пользователя |
| POST | `/api/auth/signin` | Войти и получить JWT-токен |

Регистрация:

```json
{ "username": "ivan", "password": "your_password" }
```

Вход возвращает токен:

```json
{ "token": "eyJhbGciOi..." }
```

Для всех остальных эндпоинтов передавайте токен в заголовке:

```
Authorization: Bearer <token>
```

### Теги

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/tags` | Получить все теги |
| GET | `/api/tags/{id}` | Получить тег по ID |
| POST | `/api/tags` | Создать тег |
| PUT | `/api/tags/{id}` | Обновить тег |
| DELETE | `/api/tags/{id}` | Удалить тег |

Пример тела запроса (создание и обновление):

```json
{ "tagName": "Работа", "color": "#FF5733" }
```

### Заметки

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/notes` | Получить все заметки |
| GET | `/api/notes?tag=your_tagName` | Получить заметки по названию тега |
| GET | `/api/notes?q=текст` | Поиск по заголовку и тексту |
| GET | `/api/notes/favorites` | Получить избранные заметки |
| GET | `/api/notes/{id}` | Получить заметку по ID |
| POST | `/api/notes` | Создать заметку |
| PUT | `/api/notes/{id}` | Обновить заметку |
| PUT | `/api/notes/{id}/favorite` | Добавить в избранное или убрать из него |
| DELETE | `/api/notes/{id}` | Удалить заметку |

Пример тела запроса (создание и обновление):

```json
{ "title": "Покупки", "content": "Молоко, хлеб", "tagName": "Дом" }
```

Поле `tagName` необязательное, тег с таким именем должен существовать.

## Документация API

После запуска приложения документация доступна по адресу:

http://localhost:8080/swagger-ui/index.html

## Автор

Drji

## Лицензия

MIT License