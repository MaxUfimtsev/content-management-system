# Content Management System

REST API для управления контентом медиапортала. Приложение позволяет работать со статьями, видео и подкастами, включая их отдельные эпизоды.

## Возможности

- Создание, просмотр, редактирование и удаление статей.
- Управление видео и ссылками на видеоматериалы.
- Создание и редактирование подкастов.
- Управление эпизодами подкастов.
- Проверка входных данных и обработка ошибок.
- Хранение данных в PostgreSQL.

## Запуск приложения

Для запуска потребуются Docker и Docker Compose.

1. Склонировать репозиторий:

```bash
git clone https://github.com/MaxUfimtsev/content-management-system.git
cd content-management-system
```

2. Запустить приложение:

```bash
docker compose up --build
```

При запуске Docker Compose поднимет PostgreSQL и приложение.

После запуска приложение доступно по адресу:

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

Для остановки:

```bash
docker compose down
```

## API

Основные группы эндпоинтов:

| Ресурс | Адрес |
|---|---|
| Статьи | `/api/articles` |
| Видео | `/api/videos` |
| Подкасты | `/api/podcasts` |
| Эпизоды подкаста | `/api/podcasts/{podcastId}/episodes` |

Для каждого основного ресурса реализованы операции CRUD.

Полное описание запросов и ответов доступно в Swagger UI.

## Postman

В папке `postman` находится коллекция запросов для проверки API.

Для использования импортируйте файл `content-management-system.postman_collection.json` в Postman.

## Тестирование

Для запуска тестов локально потребуется Java 21 и Maven.

```bash
mvn test
```

В проекте используются модульные и интеграционные тесты для проверки работы сервисов и API.