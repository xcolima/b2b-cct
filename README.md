# b2b-cct

Communication channels service. Today it turns order events into in-app notifications;
email, SMS and others later.

    b2b-oms ──oms.order-events──→ b2b-cct ──→ schema cct
    b2b-bff ──HTTP + service token──→ b2b-cct

- Contracts: `contracts/oms-order-events.yaml` (copy of the one in `b2b-oms`: update both together)
  and `contracts/cct-notifications.yaml`.
- A repeated `eventId` creates nothing. Unreadable events go to `oms.order-events.dlt`.
- Notifications belong to a store; read marks are per user.
- Scopes: `notifications:read` and `notifications:write`, only for `b2b-bff`.

## Local run

    make infra-up             # from the colima folder: database, storage and Kafka
    ./mvnw spring-boot:run    # http://localhost:8084/actuator/health

Tokens come from `b2b-auth` running on 8083. Swagger: http://localhost:8084/swagger-ui.html.
In production set `AUTH_BASE_URL`, `CCT_DB_PASSWORD`, `KAFKA_BOOTSTRAP_SERVERS` and the datasource URL.

## Tests

    make test       # unit and component tests, fails below 80 % coverage
    make test-u     # unit tests only
    make test-ct    # component tests only (needs Docker)
