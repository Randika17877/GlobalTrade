# GlobalTrade SCM

A multi-module Jakarta EE 10 enterprise application for global trade and supply chain management (`lk.randika:globaltrade-scm`).

## Project Structure

- `globaltrade-scm-common` — Shared models, DTOs, utilities, and common libraries.
- `globaltrade-scm-ejb` — Enterprise JavaBeans (EJB 4.0) business logic and data access layer.
- `globaltrade-scm-web` — Web layer (WAR) for HTTP/REST endpoints and UI.
- `globaltrade-scm-ear` — Enterprise Archive (EAR) packaging the EJB and Web modules.
- `docs` — Performance test plan (`GlobalTrade_SCM_Performance_Plan.jmx`) and JMeter results (`jmeter_results.jtl`, `summary.csv`).

## Tech Stack

- **Java:** 17
- **Platform:** Jakarta EE 10 (`jakarta.jakartaee-api` 10.0.0)
- **Database:** MySQL (`mysql-connector-j` 8.3.0, provided)
- **Authentication:** Auth0 `java-jwt` 4.6.0
- **Testing:** JUnit 5 (`5.10.2`), Mockito (`5.11.0`), Arquillian (`1.9.1.Final`)
- **Build:** Apache Maven (multi-module POM)

## Building & Testing

Build all modules:

```bash
mvn clean package
```

Run tests:

```bash
mvn test
```

The final deployable EAR artifact is generated in `globaltrade-scm-ear/target/`.
