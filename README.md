# Airline Reservation EJB 2.x Multi-Module EAR

This project is a sample **EJB 2.x-style** airline reservation system built as a **multi-module Maven EAR**.

## Modules

- `airline-common` (JAR)
  - Shared DTO and utility classes.
- `inventory-ejb` (EJB)
  - Stateless EJB 2.x Inventory service with JDBC DAO.
- `booking-ejb` (EJB)
  - Stateless EJB 2.x Booking service with JDBC DAO.
  - Calls `inventory-ejb` through EJB Home/Remote interfaces (inter-module EJB call).
- `notification-mdb` (EJB)
  - MDB that consumes reservation notification messages.
- `airline-rest-api` (WAR)
  - JAX-RS facade that exposes EJB operations as REST endpoints.
- `airline-ear` (EAR)
  - Assembles all modules into a deployable EAR.

## Key Requirements Covered

- EJB 2.x artifacts (`ejb-jar.xml`) in each EJB module.
- Stateless session beans and one MDB.
- JDBC + DAO pattern using `DataSource` via JNDI.
- Container-managed transactions configured in descriptors.
- Multi-module architecture with inter-module EJB invocation.
- REST API facade over EJBs.

## Build

```bash
mvn clean package
```

Build output:
- `airline-ear/target/airline-ear-1.0.0-SNAPSHOT.ear`

## Deploy And Run (WildFly / JBoss)

1. Start WildFly:

```bash
%WILDFLY_HOME%\bin\standalone.bat
```

2. From project root, provision resources and deploy:

```powershell
.\scripts\wildfly\deploy-ear.ps1 -WildFlyHome "C:\path\to\wildfly"
```

What the script does:
- Builds the EAR (`mvn clean package`) unless you pass `-SkipBuild`.
- Creates JDBC datasource `java:/jdbc/AirlineDS`.
- Creates JMS queue `queue/ReservationNotificationQueue`.
- Deploys `airline-ear/target/airline-ear-1.0.0-SNAPSHOT.ear`.

3. Initialize database schema (if your datasource DB is empty) using:

- `docs/schema.sql`

4. Verify REST endpoint:

`http://localhost:8080/airline-api/api/bookings/availability?flightNumber=AI101&travelDate=2026-03-30`

Alternative direct CLI use:

```bash
%WILDFLY_HOME%\bin\jboss-cli.bat --connect --file=scripts/wildfly/setup-and-deploy.cli
```

## REST Endpoints

Base URL after deployment:

`http://localhost:8080/airline-api/api`

- `GET /bookings/availability?flightNumber=AI101&travelDate=2026-03-30`
- `POST /bookings`

Sample HTTP requests are provided in:

- `docs/sample-requests.http`
