---
source: internal_requirement_ba.txt
converted_by: ngdangkietswe-convert-spec
method: txt-copy
date: 2026-07-10
feature: demo-sdd-datahub
---

1. Extract shared DatasetEvent and DatasetEntity to a common module (metadata-common)
2. Align DatasetEntity between modules — decide: JSONB column vs normalized schema table
3. Add global exception handler (@ControllerAdvice) for consistent error responses
4. Configure Kafka producer acks=all, retries=3 for durability
5. Change consumer to manual commit (enable-auto-commit: false) with @Transactional + commit offset after success
6. Add Spring Boot Actuator + Micrometer for health/metrics
7. Add unit/integration tests (Testcontainers for Kafka + Postgres)
8. Add Flyway/Liquibase for migration management