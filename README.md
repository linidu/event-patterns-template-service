# Event Patterns Template Service

A Spring Boot service that manages Event Pattern Templates and related metadata (fleets, trains, stocks, asset groups, categories, priorities, locations, mileposts). It exposes REST APIs, persists to PostgreSQL, and uses jOOQ for type-safe SQL. OpenAPI drives the API contract and UI docs.

- Language/runtime: Java 17+ (uses Spring Boot 3.x)
- Frameworks/libs: Spring Web, Validation, JDBC, Spring Data Commons, jOOQ, springdoc-openapi
- Packaging: Shaded executable JAR and Docker image

## Contents and layout

- src/main/java/com/eventpatternstemplate
  - Application.java – Spring Boot entry point
  - endpoint/ – REST endpoints (e.g., EventPatternsTemplatesEndpoint, GroupByEndpoint)
  - service/ – Application/business services
  - repository/ – jOOQ-based data access helpers (e.g., EventPatternTemplateQueryHelper)
  - model/ – Service-level DTOs (e.g., EventPatternTemplateResponse)
  - mapper/ – Mappers and adapters
  - config/ – Configuration constants, tables/columns, OpenAPI wiring
  - validation/, exceptions/, utils/ – Cross-cutting utilities
- src/main/resources
  - application.properties – runtime config (port, DB, management)
  - openapi/api.yaml – API contract used by openapi-generator
  - log4j2.xml, banner.txt, config/* – logging and extra resources
- src/main/docker/Dockerfile – container packaging

## Build

- Full repository build (from repo root):
  - mvn clean install
- Module-only build (from this module dir):
  - mvn clean package

Outputs:
- target/event-patterns-template-service-<version>-shaded.jar (executable)
- Docker image via docker-maven-plugin (tagged latest in dev profile)

## Run locally

From this module directory:

- With Spring Boot
  - mvn spring-boot:run
- With JAR
  - java -jar target/event-patterns-template-service-<version>-shaded.jar

Default HTTP port: 8080

Required configuration (defaults shown):
- POSTGRES_DB_URL=jdbc:postgresql://localhost:5432/<db_name>
- POSTGRES_DBUSER=<db_user>
- POSTGRES_DBPASS=<db_password>

These map to spring.datasource.* in application.properties. jOOQ dialect is Postgres; Flyway table name is schema_version (managed upstream).

## API documentation

- OpenAPI source: src/main/resources/openapi/api.yaml
- Swagger UI (springdoc):
  - http://localhost:8080/swagger-ui.html
  - or http://localhost:8080/swagger-ui/index.html

## EMAIL NOTIFICATIONS

- This service can send email notifications on certain events.
- Configuration properties (in application.properties or env vars):
  - email.notifications.enabled (default: false)
  - email.notifications.smtp.host
  - email.notifications.smtp.port
  - email.notifications.smtp.username
  - email.notifications.smtp.password
  - email.notifications.from.address
  - email.notifications.to.addresses (comma-separated)
- When enabled, the service sends emails using the configured SMTP server.
- Email content and triggers are defined in the service layer.
- Ensure SMTP settings are correct to avoid delivery issues.
- Refer to the service code for specific events that trigger email notifications.
- Make sure to monitor email sending logs for troubleshooting.
- Email notifications enhance user engagement and keep stakeholders informed about important events.
- Test email functionality in a development environment before enabling in production.

## KAFKA integration

- Event service produce messages to a Kafka topic on certain events. (run locally we use test data)
- Configuration properties (in application.properties or env vars):
  - kafka.producer.enabled (default: false)
  - kafka.bootstrap.servers
  - kafka.topic.name
  - kafka.producer.acks
- EventPatternListener that handles Kafka messages and trigger notifications.(topic: rule_event_patterns)
- When enabled, the service sends messages to the configured Kafka topic using the specified bootstrap servers.
- Message content and triggers are defined in the service layer.
- Ensure Kafka settings are correct to avoid delivery issues.
- Refer to the service code for specific events that trigger Kafka messages.
- Make sure to monitor Kafka producer logs for troubleshooting.
- Kafka integration enables real-time data streaming and event-driven architecture.


## SQL externalization (queries.conf)

- All SQL used by this module is externalized under src/main/resources/config/queries.conf.
- Access queries via ModuleConfiguration.getQuery(key) using keys defined in Constants, for example:
  - Constants.CREATE_TEMPLATES_QUERY -> INSERT main template
  - Constants.UPDATE_TEMPLATES_MAIN_DYNAMIC_QUERY -> dynamic UPDATE main template (only changed fields)
  - Constants.INSERT_TEMPLATE_*_QUERY and DELETE_TEMPLATE_*_QUERY -> child entity writes
- Repository classes call DSLContext.resultQuery(query, params...) to execute externalized SQL while still mapping results via jOOQ.
- Benefits: easier review, consistent naming, reusable across modules, and clear separation of SQL from Java.

## Notable implementation details

- Sorting and pagination use jOOQ (EventPatternTemplateQueryHelper.applySortAndPagination) mapping API properties to DB fields.
- Repository helper loads related entities (fleets, trains, stocks, etc.) with safe type handling and optional filters.
- Constants for column names, tables, and query keys are centralized under config/constants.
- Updates to the main template row are dynamic: only changed columns are updated, and last_updated_time is always refreshed.

## Testing

- Unit tests:
  - mvn test
- Module Windows helper:
  - run_tests.bat

## Troubleshooting

- Swagger UI not loading: confirm springdoc dependency and visit /swagger-ui/index.html.
- DB connection errors: verify R3M_POSTGRES_* env vars and that Postgres is reachable.
- Checkstyle warnings: the project enforces Google Java Style via the repo root checkstyle.xml; switch-case blocks must keep left curly on same line or use if/else.

