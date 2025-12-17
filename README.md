# Timestamp App

## Сервис записывает раз в секунду временную метку в БД, при недоступности БД - пишет в буфер-очередь, после восстановления соединения - данные записываются в БД

## Стек
- Java 21
- Spring Boot 3.2
- Spring Data JPA
- PostgreSQL
- H2 (тесты)
- JUnit 5
- Mockito

## Конфигурация
- application.properties - основная
- applicatuion-test.properties - тестовая (выключен шедулер, БД - H2)
