# Cards API

Spring Boot + MSSQL. Needs Java 17+, Maven and SQL Server on localhost:1433.

## Run

1. Create the database: `CREATE DATABASE TESTDB`
2. `export DB_PASSWORD='<sa password>'`
3. `mvn spring-boot:run`

The table and 25 sample rows are created on first start. Use `DB_USERNAME` / `DB_URL` if your login or server is different.

## API

- `POST /api/v1/cards`
- `PUT /api/v1/cards/{id}`
- `GET /api/v1/cards/{id}`
- `GET /api/v1/cards?page=1` (10 per page)
- `GET /api/v1/cards/{id}/converted-limit?currency=USD` (calls https://frankfurter.dev for the rate)

Postman collection is in `postman/`. Requests and responses are logged to `logs/api.log`.

## Test

`mvn test` (uses H2, no SQL Server needed)
