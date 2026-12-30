# XOxO Spring API

A Spring Boot application for multiplayer Tic Tac Toe, with REST endpoints for player/lobby/game actions and history, and WebSocket (STOMP) broadcasts for live lobby and game state updates.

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
asadmin deploy target/tictactoe-spring-1.0.0.war
```

The Payara deployment descriptor sets the application context root to `/tictactoe-springboot`.

| Interface | Path |
|---|---|
| REST base | `/tictactoe-springboot/api/v1` |
| Actuator Health | `/tictactoe-springboot/api/v1/health` |
| STOMP handshake | `/tictactoe-springboot/ws/v1` |

The project foundation has been deployed and verified on Payara Server 7.2026.12 (build 21) with JDK 25.0.5.1. Health, HTTP CORS, STOMP 1.2 connections, and broker message delivery passed the deployment smoke test.

The WAR contains a Jakarta CDI descriptor for Payara's Faces initialization and a Tyrus-native WebSocket endpoint bridge to Spring's STOMP broker. Jackson annotations use provided scope so Payara's Jackson 2 mappers and the application's Jackson 3 mapper share compatible annotations.

## Configuration

Application settings are configured in [application.properties](src/main/resources/application.properties).

| Property | Default |
|---|---|
| `tictactoe.storage.root` | `textdb` (relative to the Payara instance root) |
| `tictactoe.cors.allowed-origins` | `http://localhost:5173,http://127.0.0.1:5173` |

The storage implementation resolves relative paths against Payara's `com.sun.aas.instanceRoot`. When running locally without that property, paths resolve against the working directory. An absolute path can also be configured. The application initializes the three textdb directories on startup. The text database lives outside the deployed WAR so that records survive redeployment.

The WAR keeps a `web.xml` deployment descriptor to register the Payara STOMP endpoint listener after Tyrus initializes; the descriptor contains no application settings. It also keeps `payara-web.xml` for the Payara context root and class loader, and `beans.xml` for CDI discovery. Both local execution and Payara deployment read application settings from `application.properties`; command-line properties can override them for standalone development.

```shell
java -jar target/tictactoe-spring-1.0.0.war --tictactoe.cors.allowed-origins=http://localhost:5173,http://127.0.0.1:5173
```

## Postman collection

Import `postman/tictactoe-spring.postman_collection.json` and set `baseUrl` to your test deployment. REST workflows and event-triggering requests are in the collection; STOMP connection frames, event expectations and topic-isolation checks are documented in [tictactoe-stomp-events.md](postman/tictactoe-stomp-events.md).

## Project Specification

The full specification for gameplay, REST actions, STOMP state broadcasts, data models, storage and deployment is maintained in [STATE.md](docs/STATE.md).
