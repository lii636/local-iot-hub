# Local IoT Hub

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=data:image/svg+xml;base64,PHN2ZyByb2xlPSJpbWciIHZpZXdCb3g9IjAgMCAyNCAyNCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48dGl0bGU+SmF2YTwvdGl0bGU+PHBhdGggZD0iTTguODUxIDE4LjU2cy0uOTE3LjUzNC42NTMuNzE0YzEuOTAyLjIxOCAyLjg3NC4xODcgNC45NjktLjIxMSAwIDAgLjU1Mi4zNDYgMS4zMjEuNjQ2LTQuNjk5IDIuMDEzLTEwLjYzMy0uMTE4LTYuOTQzLTEuMTQ5TTguMjc2IDE1LjkzM3MtMS4wMjguNzYxLjU0Mi45MjRjMi4wMzIuMjA5IDMuNjM2LjIyNyA2LjQxMy0uMzA4IDAgMCAuMzg0LjM4OS45ODcuNjAyLTUuNjc5IDEuNjYxLTEyLjAwNy4xMy03Ljk0Mi0xLjIxOE0xMy4xMTYgMTEuNDc1YzEuMTU4IDEuMzMzLS4zMDQgMi41MzMtLjMwNCAyLjUzM3MyLjkzOS0xLjUxOCAxLjU4OS0zLjQxOGMtMS4yNjEtMS43NzItMi4yMjgtMi42NTIgMy4wMDctNS42ODggMC0uMDAxLTguMjE2IDIuMDUxLTQuMjkyIDYuNTczTTE5LjMzIDIwLjUwNHMuNjc5LjU1OS0uNzQ3Ljk5MWMtMi43MTIuODIyLTExLjI4OCAxLjA2OS0xMy42NjkuMDMzLS44NTYtLjM3My43NS0uODkgMS4yNTQtLjk5OC41MjctLjExNC44MjgtLjA5My44MjgtLjA5My0uOTUzLS42NzEtNi4xNTYgMS4zMTctMi42NDMgMS44ODcgOS41OCAxLjU1MyAxNy40NjItLjcgMTQuOTc3LTEuODJNOS4yOTIgMTMuMjFzLTQuMzYyIDEuMDM2LTEuNTQ0IDEuNDEyYzEuMTg5LjE1OSAzLjU2MS4xMjMgNS43Ny0uMDYyIDEuODA2LS4xNTIgMy42MTgtLjQ3NyAzLjYxOC0uNDc3cy0uNjM3LjI3Mi0xLjA5OC41ODdjLTQuNDI5IDEuMTY1LTEyLjk4Ni42MjMtMTAuNTIyLS41NjggMi4wODItMS4wMDYgMy43NzYtLjg5MiAzLjc3Ni0uODkyTTE3LjExNiAxNy41ODRjNC41MDMtMi4zNCAyLjQyMS00LjU4OS45NjgtNC4yODUtLjM1NS4wNzQtLjUxNS4xMzgtLjUxNS4xMzhzLjEzMi0uMjA3LjM4NS0uMjk3YzIuODc1LTEuMDExIDUuMDg2IDIuOTgxLS45MjggNC41NjIgMC0uMDAxLjA3LS4wNjIuMDktLjExOE0xNC40MDEgMHMyLjQ5NCAyLjQ5NC0yLjM2NSA2LjMzYy0zLjg5NiAzLjA3Ny0uODg4IDQuODMyLS4wMDEgNi44MzYtMi4yNzQtMi4wNTMtMy45NDMtMy44NTgtMi44MjQtNS41MzkgMS42NDQtMi40NjkgNi4xOTctMy42NjUgNS4xOS03LjYyN005LjczNCAyMy45MjRjNC4zMjIuMjc3IDEwLjk1OS0uMTUzIDExLjExNi0yLjE5OCAwIDAtLjMwMi43NzUtMy41NzIgMS4zOTEtMy42ODguNjk0LTguMjM5LjYxMy0xMC45MzcuMTY4IDAtLjAwMS41NTMuNDU3IDMuMzkzLjYzOSIvPjwvc3ZnPg==&logoColor=white)![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)  
![Liquibase](https://img.shields.io/badge/Liquibase-2962FF?style=for-the-badge&logo=liquibase&logoColor=white)![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)![Nginx](https://img.shields.io/badge/Nginx-009639?style=for-the-badge&logo=nginx&logoColor=white)![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)  
![JUnit](https://img.shields.io/badge/JUnit-25A162?style=for-the-badge&logo=junit5&logoColor=white)![Mockito](https://img.shields.io/badge/Mockito-78A641?style=for-the-badge&logoColor=white)![Testcontainers](https://img.shields.io/badge/Testcontainers-291A3B?style=for-the-badge&logo=docker&logoColor=white)

Local IoT Hub provides a common interface for managing local IoT devices on a trusted LAN. Protocol adapters let the hub control devices and sync their state with their gateways on a schedule. The included MegaD adapter translates lighting commands into gateway requests and reads back port states so the hub can track changes made outside the app.

## Features

- **Adapters** — protocol-specific integration behind a shared domain model
- **Gateways & devices** — register gateways, keep a device inventory per gateway
- **Control** — turn devices on/off, change levels if the device supports it
- **State sync** — read device states from gateways with updates enabled at startup and hourly by default 
- **Deploy** — Docker Compose with Nginx, scripted image deploy for a LAN host

## Tech stack

- Java 21, Spring Boot (Web, Security, Data JPA, Validation, Actuator)
- PostgreSQL, Liquibase
- Docker, Docker Compose, Nginx
- GitHub Actions CI
- JUnit 5, Mockito, Testcontainers, Postman

## Setup

Copy the env template and set values:

```bash
cp .env.example .env
```

| Variable | Purpose |
|----------|---------|
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | Database credentials |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | HTTP Basic credentials for the admin API |
| `APP_LOG_FORMAT` | Log output format: `text` (default) or `json` |

## Run

```bash
docker compose up --build -d
```

Once healthy, open the [web interface](http://localhost/home).

| Service | Role |
|---------|------|
| `db` | PostgreSQL 16 |
| `app` | Spring Boot API |
| `nginx` | Reverse proxy on port **80** |

Stop the stack:

```bash
docker compose down
```

## Adding a protocol

To add a protocol, follow the MegaD package as a template. Spring picks up new beans automatically via the dispatchers.

1. Add a `Protocol` enum value.
2. Add an `EncodedCommand` payload type and permit it on the sealed `EncodedCommand` interface.
3. Implement `SwitchCommandEncoder` (and matching `CommandValidator`) beans — one pair per supported `ControlKey`.
4. Implement `GatewayClient` — send encoded commands to the gateway.
5. (Optional) Implement `GatewayStatusReader` — required only for state sync.

Steps 1–4 cover control, step 5 is the sync extension point.

## Testing

The suite is a full testing pyramid: fast unit tests, Spring MVC tests, PostgreSQL integration tests via Testcontainers, and e2e via Postman.

Run unit and MVC tests:

```bash
./gradlew test
```

Run all checks, including Checkstyle and PostgreSQL integration tests (requires Docker):

```bash
./gradlew check
```

Run e2e (requires Docker and the Postman CLI):

```bash
./scripts/compose-e2e.sh
```

## Security

Built for a **trusted LAN**. Do not expose port 80 to the internet or untrusted networks.
