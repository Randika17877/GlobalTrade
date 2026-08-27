# GlobalTrade SCM — Supply Chain Management System Modernization

Jakarta EE 10 multi-module prototype for GlobalTrade Logistics Corporation,
built for **JIAT/BCD II/EX/01 — Business Component Development II**.

## Module layout (split directory structure)

```
globaltrade-scm/
├── pom.xml                      Parent POM — orchestrates the build, dependency versions
├── globaltrade-scm-common/      Shared DTOs, enums, custom exceptions (plain jar)
├── globaltrade-scm-ejb/         Entities, Timers, Interceptors, Services, Security (ejb jar)
├── globaltrade-scm-web/         JAX-RS Logistics API (war)
└── globaltrade-scm-ear/         Packages ejb + web + common into one deployable unit (ear)
```

## Where each learning outcome is demonstrated

| Learning outcome | Where |
|---|---|
| Timer services (declarative + programmatic) | `ejb/timer/ShipmentTrackingTimerBean`, `ejb/timer/InventoryReplenishTimerBean` |
| Interceptors (class-level + method-level, multiple per bean) | `ejb/interceptor/LogisticsAuditInterceptor`, `ejb/interceptor/VendorValidationInterceptor`, bound in `ejb-jar.xml` |
| Transaction demarcation (CMT + BMT) | `ejb/service/ShipmentServiceBean` (CMT, mixed attributes), `ejb/service/TransactionalOrderProcessorBean` (BMT) |
| Security (declarative + programmatic, RBAC) | `ejb/security/LogisticsSecurityManagerBean`, `web/api/*Resource` `@RolesAllowed`, `web.xml` |
| Exception handling (application vs. system exceptions) | `common/exception/LogisticsSystemException` (checked, `rollback=false`), `common/exception/SupplyChainRollbackException` (unchecked, `rollback=true`) |
| EJB best practices / remote vs. local | `ejb/service/ShipmentServiceLocal` + `ShipmentServiceRemote`, `ejb/service/OrderProcessorLocal` (local only) |
| Split directory / packaging strategy | This module layout + `ear/pom.xml` explicit `maven-ear-plugin` module mapping |

## Building

> This container's network policy does not allow reaching Maven Central,
> so the build below has **not** been executed here — it has not been
> verified to compile in this environment. Run it on a machine with
> normal internet access (or your own Nexus/Artifactory mirror) before
> submission.

```bash
mvn -q clean package
```

This produces `globaltrade-scm-ear/target/globaltrade-scm.ear`.

## Deploying to Payara

1. Start Payara Server or Payara Micro.
2. Create the MySQL 8.0 schema:
   ```sql
   CREATE DATABASE globaltrade_scm CHARACTER SET utf8mb4;
   CREATE USER 'globaltrade_app'@'%' IDENTIFIED BY '<choose-a-strong-password>';
   GRANT ALL PRIVILEGES ON globaltrade_scm.* TO 'globaltrade_app'@'%';
   ```
3. Export the connection details the `glassfish-resources.xml` pool expects
   (or edit that file directly for a local/dev deploy):
   ```bash
   export DB_HOST=localhost
   export DB_USER=globaltrade_app
   export DB_PASSWORD=<your-password>
   ```
4. Deploy:
   ```bash
   asadmin deploy globaltrade-scm-ear/target/globaltrade-scm.ear
   ```
5. Configure the JAAS realm `globaltrade-scm-realm` referenced in `web.xml`
   and map users to the roles declared in `application.xml`
   (`LOGISTICS_COORDINATOR`, `CUSTOMS_AGENT`, `WAREHOUSE_MANAGER`,
   `VENDOR_REPRESENTATIVE`, `SYSTEM_ADMIN`).
6. Verify:
   ```bash
   curl -k https://localhost:8181/globaltrade-scm/api/metrics
   ```

## Running the tests

- `mvn -q -pl globaltrade-scm-ejb test` runs the Mockito-based unit tests
  against `VendorValidationInterceptor` (no container required).
- `mvn -q -pl globaltrade-scm-ejb verify` additionally runs the
  Arquillian `ShipmentLifecycleIT` in-container tests, which require a
  managed Payara installation on the machine running the build (see
  `arquillian.xml` you add per your local Payara install path — not
  included here since the path is environment-specific).

## Known limitations of this prototype

- The MySQL driver version and Jakarta EE API version pins in the parent
  POM should be checked against whatever Payara version you deploy to.
- `glassfish-resources.xml` externalises credentials via `${ENV=...}`
  placeholders; set the corresponding OS environment variables before
  deploying rather than hardcoding credentials in the file.
- The Arquillian test's exact configuration (`arquillian.xml`) is
  intentionally left out of source control here, since it must point at
  a Payara installation path local to whoever runs the build.
