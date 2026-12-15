# FinCare

FinCare is a university banking application. The JavaFX desktop client manages multi-currency accounts (EUR, USD, UAH), saved recipients, transfers, deposits and transaction history. Administrators approve users and bank accounts. The client talks to the FinCare Spring Boot REST API; only the backend connects to PostgreSQL.

## Requirements

- JDK 21
- Maven 3.9+
- Running FinCare backend at `http://localhost:8080` (see `../FinCare-backend`)
- A graphical desktop for JavaFX

## Run

```bash
export JAVA_HOME="$HOME/.jdks/jdk-21.0.12.1+1"
mvn clean javafx:run
```

`BankApi` reads `FINCARE_API_URL` from the process environment, then `.env` in the project root, and defaults to `http://localhost:8080`. Use the server root without `/api`; the client adds that prefix.

```dotenv
FINCARE_API_URL=http://localhost:8080
```

## Tests

```bash
export JAVA_HOME="$HOME/.jdks/jdk-21.0.12.1+1"
mvn clean test
```

Tests load JavaFX scenes and therefore require a graphical display.

## Structure

Java sources live under `src/main/java/com/fincarefrontend/` in domain packages (accounts, beneficiaries, transfers, users, audits, api). FXML, CSS and translations are under `src/main/resources/com/fincarefrontend/`. Each domain exposes records, DAO interfaces with HTTP implementations, and services wired through the `Factory` enum; JavaFX controllers handle only view state and call those services.
