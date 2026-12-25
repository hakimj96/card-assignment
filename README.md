# Cards API

A Spring Boot REST API for managing credit cards, backed by Microsoft SQL Server.

## Assignment checklist

| Requirement | Where to find it |
|---|---|
| Project structure | See [Project structure](#project-structure) |
| Postman collection | `postman/cards-api.postman_collection.json` |
| Request and response logging | `ApiLoggingFilter`, written to `logs/api.log` |
| MSSQL database `TESTDB` | `application.yml`, `schema.sql`, `data.sql` |
| `@Transactional` on insert, update and get | `CardService` |
| Pagination, 10 records per page | `GET /api/v1/cards?page=1` |
| Nested third-party API call | `GET /api/v1/cards/{id}/converted-limit?currency=USD` |

## Run

You need Java 17+, Maven, and SQL Server on `localhost:1433`.

**1. Start SQL Server.** Skip this if you already have one. With Docker:

```
docker run -d --name mssql -p 1433:1433 -e ACCEPT_EULA=Y -e "MSSQL_SA_PASSWORD=<sa password>" mcr.microsoft.com/mssql/server:2022-latest
```

The password needs at least 8 characters, with upper case, lower case and a number or symbol.

**2. Create the database.** Run `CREATE DATABASE TESTDB` in any SQL client, or with Docker (wait a few seconds after step 1):

```
docker exec mssql /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "<sa password>" -C -Q "CREATE DATABASE TESTDB"
```

**3. Set the password and start the app** from the project folder.

macOS or Linux:

```bash
export DB_PASSWORD='<sa password>'
mvn spring-boot:run
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD='<sa password>'
mvn spring-boot:run
```

The API runs on `http://localhost:8080`. The table and 25 sample cards are created on first start.
If your login or server is different, also set `DB_USERNAME` or `DB_URL` (a JDBC URL).

## API

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/cards` | Create a card |
| PUT | `/api/v1/cards/{id}` | Update a card |
| GET | `/api/v1/cards/{id}` | Get one card |
| GET | `/api/v1/cards?page=1` | List cards, 10 per page |
| GET | `/api/v1/cards/{id}/converted-limit?currency=USD` | Convert the credit limit from MYR, using live rates from [Frankfurter](https://frankfurter.dev) |

Example body for creating a card (`4111111111111111` is a public test number):

```json
{
  "cardholderName": "Ali bin Abu",
  "cardNumber": "4111111111111111",
  "cardType": "GOLD",
  "creditLimit": 5000.00
}
```

- `cardType`: `CLASSIC`, `GOLD` or `PLATINUM`
- `status` (update only): `ACTIVE`, `BLOCKED` or `CLOSED`

Invalid input returns 400 with the reason for each field, for example `"cardType": "must be one of CLASSIC, GOLD, PLATINUM"`.

To try everything, import the Postman collection and run it from top to bottom. The error cases expect a 400 or 404 response.

## Project structure

Packages under `src/main/java/com/bangkim/cardsapi`:

| Package | Purpose |
|---|---|
| `controller` | HTTP endpoints and input validation |
| `service` | Business logic and transactions |
| `repository` | Database access |
| `entity` | Database table mapping |
| `dto` | Request and response bodies |
| `client` | Calls to the exchange rate API |
| `config` | HTTP client setup and timeouts |
| `exception` | Converts errors to JSON responses |
| `logging` | API logging and card number masking |

## Design notes

- Only the masked card number is saved, and card numbers are masked in the API log.
- The currency conversion reads the card in a transaction, but calls the exchange rate API outside it, so a slow third party does not hold a database connection.
- There is no authentication, as it is outside the scope of the assignment.

## Test

`mvn test` runs the automated tests. They use an in-memory H2 database, so SQL Server is not needed.
