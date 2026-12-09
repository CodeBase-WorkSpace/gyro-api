<div align="center">

# Gyro API

**Kotlin and Spring Boot backend for Gyro, a Persian-first nutrition and health tracker.**

[![CI](https://github.com/CodeBase-WorkSpace/gyro-api/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/CodeBase-WorkSpace/gyro-api/actions/workflows/ci.yml)
[![API contract](https://github.com/CodeBase-WorkSpace/gyro-api/actions/workflows/contract-ci.yml/badge.svg?branch=main)](https://github.com/CodeBase-WorkSpace/gyro-api/actions/workflows/contract-ci.yml)
[![Release](https://img.shields.io/github/v/release/CodeBase-WorkSpace/gyro-api?sort=semver)](https://github.com/CodeBase-WorkSpace/gyro-api/releases)
[![License: AGPL-3.0-only](https://img.shields.io/badge/license-AGPL--3.0--only-blue.svg)](LICENSE)

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)

</div>

---

Gyro API serves the versioned HTTP API for [Gyro Web](https://github.com/CodeBase-WorkSpace/gyro-web). It handles
authentication, foods and meals, goals, progress, notifications, subscriptions and billing.

This repository is standalone. It holds the source, PostgreSQL migrations, the OpenAPI contract, tests, a local Compose
setup and synthetic contributor data. Production configuration and credentials are not in this repository.

## Contents

- [Architecture](#architecture)
- [Quick start](#quick-start)
- [Local billing simulation](#local-billing-simulation)
- [Validate a change](#validate-a-change)
- [Provider behavior in local development](#provider-behavior-in-local-development)
- [Releases and container image](#releases-and-container-image)
- [Contributing](#contributing)
- [License](#license)

## Architecture

The API is a modular monolith. Each module owns its domain, application services, persistence and web layer.

```mermaid
flowchart LR
    web["Gyro Web<br/>(Next.js PWA)"] -->|"HTTPS /api/v1"| api
    subgraph api["Gyro API (Spring Boot)"]
        direction TB
        auth[auth] --- user[user]
        food[food] --- diary[diary]
        goal[goal] --- progress[progress]
        weight[weight] --- daily[daily_score]
        subscription[subscription] --- notification[notification]
    end
    api --> pg[("PostgreSQL 17<br/>Flyway migrations")]
    api --> redis[("Redis 7<br/>cache and coordination")]
    notification -->|"outbox"| pg
```

| Module | Responsibility |
| --- | --- |
| `auth` | Signup, login, verification codes, JWT tokens |
| `user` | Profiles, account settings, account deletion |
| `food` | Food catalog and search |
| `diary` | Meals and daily food entries |
| `goal` | Nutrition goals and the nutrition coach |
| `progress`, `weight`, `daily_score` | Progress views, weight history and daily scores |
| `subscription` | Plans, prices, checkout, PayPing billing, entitlements, trials |
| `notification` | Scheduled reminders and delivery through a database outbox |
| `common` | Security, errors, time, configuration |

| Part | Choice |
| --- | --- |
| Language and framework | Kotlin 2.2, Spring Boot 4.0, Java 25 |
| Persistence | PostgreSQL 17, Flyway, Hibernate and jOOQ |
| Cache and coordination | Redis 7 |
| API contract | OpenAPI 3 at [`openapi/openapi.json`](openapi/openapi.json), checked in CI for breaking changes |
| Tests | JUnit 5 and Testcontainers |
| Versioning policy | [`docs/api-versioning.md`](docs/api-versioning.md) |

## Quick start

Prerequisites: Java 25 and Docker with Compose.

```bash
cp .env.example .env
docker compose up -d

set -a
source .env
set +a
./gradlew bootRun
```

The API listens on `http://localhost:8080`. In local development, OpenAPI JSON is available at
`http://localhost:8080/api-docs` and Swagger UI at `http://localhost:8080/swagger-ui`.

After Flyway creates the schema, load synthetic foods for a contributor journey:

```bash
./scripts/seed-contributor-demo.sh
```

The fixture is idempotent and inserts only `Example Oat Bowl` and `Example Lentil Soup`. It contains no user account,
production data, or production catalog rows. Register a fresh local account through the web app using the log-only
verification flow, then search for either example food.

Stop local infrastructure without deleting its database volume:

```bash
docker compose stop
```

## Local billing simulation

PayPing is disabled in the contributor environment. Tests use `FakeBillingProvider`, and the development profile has
an opt-in browser simulator:

```bash
# Add this to the ignored .env file, then restart the API.
BILLING_DEMO_ENABLED=true
```

The simulator offers success, failure, and pending outcomes and follows the normal callback and verification path. It
never charges a card or contacts PayPing. Its in-memory state resets when the API restarts.

Production uses `PayPingBillingProvider` only when private deployment configuration enables it and supplies
`PAYPING_API_KEY`. Never place provider credentials or production return URLs in this repository.

## Validate a change

```bash
./scripts/verify-flyway-migration-immutability.sh
./gradlew --no-daemon test
./gradlew --no-daemon verifyOpenApi
./gradlew --no-daemon bootJar
docker build -t gyro-api:local .
```

Integration tests use Testcontainers and require Docker. Never edit a migration that already exists on `main`; add a
new versioned migration instead.

When a controller or DTO changes, run `./gradlew generateOpenApi`, review the contract diff, and rerun
`./gradlew verifyOpenApi`. Coordinate any breaking or incompatible change with the frontend's pinned contract.

## Provider behavior in local development

The contributor configuration keeps outbound services safe by default:

| Capability | Local behavior |
| --- | --- |
| Signup and login verification | Structured log-only adapters |
| Billing | Fake provider in tests; opt-in browser simulator |
| Product email and SMS | Disabled |
| Web Push | Disabled until a local VAPID key pair is supplied |
| Telegram delivery and linking | Disabled |

## Releases and container image

A version tag such as `v0.1.0` starts the [release workflow](.github/workflows/release.yml). It builds the image, pushes
it to the GitHub Container Registry, and writes the image digest and the source commit in the
[GitHub release](https://github.com/CodeBase-WorkSpace/gyro-api/releases).

```bash
docker pull ghcr.io/codebase-workspace/gyro-api:v0.1.0
```

Deployments pin the image by digest, not by tag.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before you open a change. Every pull request runs the CI checks: tests, JAR and
image build, OpenAPI contract checks and a Gitleaks secret scan.

For security reports, follow [SECURITY.md](SECURITY.md). Do not publish exploit details in an issue.

## License

The application source is licensed under [AGPL-3.0-only](LICENSE). The Gyro name and service identity have a separate
[trademark notice](TRADEMARKS.md).
