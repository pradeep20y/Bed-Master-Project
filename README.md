# BedMaster

A hospital bed-management backend that handles the full patient flow — from admission request through smart bed routing, assignment, transfer, cleaning, discharge, and event-driven notifications — plus an operational KPI dashboard for hospital administrators.

Built as a modular Spring Boot monolith. Nine domain modules communicate through Spring's `ApplicationEvent` pub-sub pattern, so adding a new workflow (e.g., a new notification channel) rarely requires changing existing modules.

---

## Tech Stack

| Layer | Choice |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.0 |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8+ |
| Security | Spring Security + JWT (jjwt 0.13) |
| API docs | Springdoc OpenAPI 2.6 (Swagger UI) |
| Build | Maven (via `mvnw` wrapper) |
| Boilerplate | Lombok |

---

## Module Overview

| Module | Responsibility |
|---|---|
| `module_1` | Authentication, users, roles, audit log (AOP-driven) |
| `module_2` | Facility / Unit / Room / Bed configuration |
| `module_3` | Patient admission requests and triage notes |
| `module_4` | Bed assignment, patient stay tracking, transfers |
| `module_5` | Smart routing engine — rule-based, JSON-configurable bed matching |
| `module_6` | Bed out-of-service and cleaning request lifecycle |
| `module_7` | Discharge planning and bed release |
| `module_8` | Operational KPI snapshots (scheduled every 5 min) |
| `module_9` | Event-driven notifications |

---

## Prerequisites

- **Java 17** (JDK)
- **MySQL 8+** running locally on `localhost:3306`
- **Git** (to clone)

Maven is bundled via the `mvnw` wrapper — no separate install needed.

---

## Setup

### 1. Clone the repo
```bash
git clone https://github.com/manojkumar3910/bed-master.git
cd bed-master
```

### 2. Create the database
The app auto-creates the schema on first run (`createDatabaseIfNotExist=true` in JDBC URL), but you need MySQL running with a user that can create databases.

Default config in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bedmaster_dev?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=user
```

If your MySQL credentials are different, edit those three lines.

### 3. (Optional) Override the JWT secret
For local development the default in `application.properties` is fine. For anything beyond dev, override:
```properties
spring.app.jwtSecret=<your-base64-encoded-secret-at-least-256-bits>
spring.app.jwtExpirationMs=86400000
```

---

## Run

### Development (Maven, with hot reload via IDE)
```bash
./mvnw spring-boot:run
```

### Build a JAR and run it
```bash
./mvnw clean package -DskipTests
java -jar target/bed-service-0.0.1-SNAPSHOT.jar
```

### Run tests only
```bash
./mvnw test
```

To run a single test class:
```bash
./mvnw test -Dtest=KpiCalculationServiceTest
```

The app listens on **`http://localhost:8085`** (configurable via `server.port`).

---

## Using the API

### Interactive — Swagger UI
Open in any browser:
```
http://localhost:8085/swagger-ui.html
```

Every endpoint is grouped by module (Authentication, Facilities, Beds, Routing, etc.) with auto-generated request/response schemas.

**To authenticate inside Swagger UI:**
1. Find `POST /signin` under **Authentication**, click "Try it out", enter credentials, Execute
2. Copy the `accessToken` from the response
3. Click the green **Authorize** button at the top right
4. Paste the token (no `Bearer ` prefix — Swagger adds it) → Authorize → Close
5. Every subsequent call from Swagger UI now includes the auth header

### Programmatic — curl
```bash
# Get a token
TOKEN=$(curl -s -X POST http://localhost:8085/signin \
  -H "Content-Type: application/json" \
  -d '{"email":"<your-user>","password":"<password>"}' | jq -r .accessToken)

# Call any endpoint
curl -H "Authorization: Bearer $TOKEN" http://localhost:8085/ops/reports/latest
```

### Postman collections
Four Postman collections live at the repo root:
- `BedMaster-Integrated.postman_collection.json` — end-to-end flow
- `BedMaster-Module3-5.postman_collection.json` — admission, triage, routing
- `BedMaster-EVS-Notification.postman_collection.json` — EVS and notifications
- `EVS_Module6.postman_collection.json` — cleaning and OOS

---

## Project Layout

```
bed-master/
├── src/main/java/com/bedmaster/
│   ├── BedmasterApplication.java          # @SpringBootApplication entry point
│   ├── config/
│   │   └── OpenApiConfig.java             # Swagger + JWT bearer scheme
│   └── module/
│       ├── common/                        # Shared events + exceptions
│       ├── module_1/ ... module_9/        # Domain modules (controller/service/entity/repo)
├── src/main/resources/
│   └── application.properties             # DB, JWT, Swagger config
├── src/test/java/...                      # Unit tests
├── pom.xml                                # Maven build
└── mvnw / mvnw.cmd                        # Maven wrapper scripts
```

---

## Common Properties Worth Knowing

| Property | Default | Purpose |
|---|---|---|
| `server.port` | 8085 | HTTP port |
| `kpi.facility.refresh-ms` | 300000 | Module 8 facility snapshot interval (ms) |
| `kpi.hourly.cron` | `0 0 * * * *` | Module 8 per-unit snapshot schedule (Spring 6-field cron) |
| `spring.app.jwtExpirationMs` | 86400000 | JWT lifetime (ms) — default 24h |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate schema sync (set to `validate` once you adopt migrations) |

---

## Troubleshooting

**App fails to start with `Cannot connect to database`**
MySQL isn't running, or credentials in `application.properties` don't match yours. Verify with `mysql -u root -p` first.

**`/swagger-ui.html` loads but shows no operations**
The OpenAPI JSON path is being blocked by Spring Security. Make sure `/api-docs/**` is in the permit list of `SecurityConfig`.

**Module 8 KPIs all show zero**
The chain `Facility → Unit → Room → Bed` must be intact. Beds with no `roomID` (or pointing to a non-existent room) are invisible to module 8. Check via:
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8085/ops/reports?scope=FACILITY
```
to see all facility snapshots and find the one that matches where your beds actually live.

**`@Scheduled` methods don't fire**
The class must be a Spring bean (`@Component`) and the app must have `@EnableScheduling` (it does — on `BedmasterApplication`).
