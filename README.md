# XOxO Spring API

A Spring Boot application for multiplayer Tic Tac Toe, with live gameplay over WebSocket (STOMP) and REST endpoints for player, lobby and round history.

## Requirements

- JDK 25
- Spring Boot 4.2.1 (configured in pom.xml)
- Maven or the included Maven Wrapper
- Payara Server 7.2026.12, the target deployment server

## Getting Started

1. Clone the repository.

```shell
git clone https://github.com/yukiroow/tictactoe-springboot.git
```

2. Build and package the project as a WAR using JDK 25.

```shell
mvn clean package
```

Alternatively, on Windows, use `mvnw.cmd clean package`.

3. Start your Payara 7.2026.12 instance with JDK 25.

```shell
asadmin start-domain
```

4. Deploy the WAR to Payara.

```shell
asadmin deploy target/tictactoe-springboot-1.0.0.war
```

The Payara deployment descriptor sets the application context root to `/tictactoe-springboot`.

The target runtime is specified for the migration. Build and deployment compatibility will be verified during implementation.

## Configuration

Configure the servlet context parameters in [WEB-INF/web.xml](src/main/webapp/WEB-INF/web.xml).

| Context parameter | Default |
|---|---|
| `tictactoe.storage.root` | `textdb` (relative to the Payara instance root) |
| `tictactoe.cors.allowed-origins` | `http://localhost:5173,http://127.0.0.1:5173` |

The storage implementation will resolve relative paths against Payara's `com.sun.aas.instanceRoot`. An absolute path can also be configured. The text database lives outside the deployed WAR so that records survive redeployment.

## Postman collection

Import `postman/tictactoe-spring.postman_collection.json` and set `baseUrl` to your test deployment.

## Project Specification

The full specification for gameplay, REST and STOMP routes, data models, storage and deployment is maintained in [STATE.md](docs/STATE.md).
