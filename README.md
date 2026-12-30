# Tic Tac Toe Spring Boot API

Spring Boot backend for the multiplayer Tic Tac Toe client. It provides REST commands and paginated history, stores completed game history in text files, and broadcasts lobby state changes over STOMP. The current architecture, payloads, storage, and deployment specifics are in [`docs/PROJECT.md`](docs/PROJECT.md).

## Requirements

- JDK 25
- Maven or the included Maven Wrapper
- Payara Server 7.2026.12 for the target WAR deployment

## Build and test

```shell
./mvnw clean package
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

The build runs the backend test suite and creates `target/tictactoe-spring-1.0.0.war`.

## Run locally

Run the packaged application with the default context path and settings:

```shell
java -jar target/tictactoe-spring-1.0.0.war
```

Local REST base: `http://localhost:8080/tictactoe-springboot/api/v1`

Health: `http://localhost:8080/tictactoe-springboot/api/v1/health`

STOMP handshake: `ws://localhost:8080/tictactoe-springboot/ws/v1`

## Configuration

Application properties are in [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Property | Default | Purpose |
|---|---|---|
| `server.servlet.context-path` | `/tictactoe-springboot` | Application URL prefix |
| `tictactoe.storage.root` | `textdb` | Root for player, lobby, and round records |
| `tictactoe.cors.allowed-origins` | `http://localhost:5173,http://127.0.0.1:5173` | Allowed browser origins |
| `management.endpoints.web.base-path` | `/api/v1` | Actuator base path |
| `management.endpoints.web.exposure.include` | `health` | Exposed actuator endpoint |

For Payara, relative storage paths resolve against the Payara instance root. For standalone execution they resolve against the process working directory. Override a property with a Spring command-line argument or environment/property source.

## Deploy to Payara

The WAR uses `/tictactoe-springboot` as its Payara context root. Start the domain and deploy the packaged WAR:

```shell
asadmin start-domain
asadmin deploy target/tictactoe-spring-1.0.0.war
```

`WEB-INF/payara-web.xml` configures the context root and classloader. `WEB-INF/beans.xml` enables CDI discovery. `WEB-INF/web.xml` registers a listener that adds the Tyrus WebSocket endpoint after container initialization; application properties remain in Spring configuration. The Payara bridge forwards WebSocket traffic to Spring's STOMP handler.

## API and tools

All actions use REST. STOMP topics carry lobby updates to subscribers. The Postman collection is in [`postman/tictactoe-spring.postman_collection.json`](postman/tictactoe-spring.postman_collection.json); connection frames and event behavior are documented in [`postman/tictactoe-stomp-events.md`](postman/tictactoe-stomp-events.md).

See [`docs/PROJECT.md`](docs/PROJECT.md) for routes, request/response models, state transitions, event topics, storage layout, implementation packages, and known limitations.
