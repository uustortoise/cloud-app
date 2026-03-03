# Cloud App Server

This repository contains the cloud/server backend used alongside Beta 5.5 and Beta 6.
It is a multi-module Java Spring Cloud system for sensor ingestion, behavior analysis,
report generation, notification delivery, and app/admin APIs.

## Tech Stack

- Java 8+ with Maven multi-module build
- Spring Boot 2.7.18
- Spring Cloud 2021.0.8 (Eureka + Gateway)
- MyBatis-Plus + dynamic datasource
- MySQL + ClickHouse
- Redis + RabbitMQ

## Modules

- `h-parent`: Maven parent/aggregator
- `h-eureka-server`: service registry
- `h-gateway`: API gateway and fallback
- `h-user-manage`: business APIs, auth, app endpoints, report query/update, chat MQ
- `h-nxt-onboarding`: NXT raw payload ingestion and unpacking
- `h-analysis`: minute/day/week/month analysis, report text generation, notifications
- `h-service-api`: shared API interface contracts
- `h-model`: shared models/entities/DTOs
- `h-common`, `h-common-utils`, `h-constants`, `h-push-utils`: shared utilities/constants
- `sql`: schema and migration SQL for MySQL/ClickHouse

## Runtime Ports (dev profile)

- Eureka: `19526`
- Gateway: `9527`
- User Manage: `19527`
- NXT Onboarding: `19529`
- Analysis: `19530`

## High-Level Data Flow

1. Devices send payloads to gateway path `/nxt/write`.
2. Gateway routes to `nxt-onboarding`.
3. `nxt-onboarding` writes raw payloads to MQ, unpacks and stores raw sensor data.
4. `h-analysis` scheduled jobs compute minute-level events and day/week/month reports.
5. `h-analysis` sends report/notification MQ messages and persists generated content.
6. `h-user-manage` serves web/app APIs for users, reports, survey/health, device/group management.

## Build

From repository root:

```bash
mvn -f h-parent/pom.xml clean verify -Pdev
```

Artifacts are copied to `build/` by the parent `maven-antrun-plugin`.

## Local Start Sequence

1. Start infrastructure: MySQL, ClickHouse, Redis, RabbitMQ.
2. Start Eureka: `h-eureka-server`.
3. Start Gateway: `h-gateway`.
4. Start services: `h-user-manage`, `h-nxt-onboarding`, `h-analysis`.

## Notes

- Profiles are controlled by Maven profile property `spring.active` (`dev` or `test`).
- Configuration currently lives in `application-*.yml` files under each service module.
- Before publishing publicly, move hardcoded secrets/tokens out of source and rotate them.
