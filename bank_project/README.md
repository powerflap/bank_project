# Bank Cards REST 

## Возможности
- **Java 17**, **Spring Boot**
- Аутентификация через **JWT**, роли `ADMIN` / `USER`
- CRUD для карт, переводы между своими картами
- **AES**-шифрование номеров карт в БД, маскирование номеров в ответах
- Миграции через **Liquibase**
- **Docker Compose** (Postgres + приложение)
- Swagger UI доступен по адресу: `/swagger-ui/index.html`

## Тестовые учётные записи (создаются при старте приложения)
- **admin / admin** — роль `ADMIN`
- **user / user** — роль `USER` (с двумя примерами карт)

## Запуск с помощью Docker
```bash
mvn clean package
docker-compose up --build
