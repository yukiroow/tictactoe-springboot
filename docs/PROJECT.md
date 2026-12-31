# Spring Boot Backend Project Guide

## Purpose

This repository provides the backend for the multiplayer Tic Tac Toe React client. It exposes REST endpoints for player and lobby actions plus historical reads, keeps active lobby state in memory, writes completed move history to a text-file store, and publishes live lobby updates through STOMP. The deployable artifact is a WAR for standalone execution or Payara Server.

## Technology and source layout

- Java 25 and Spring Boot 4.2.1.
- Spring MVC, Jakarta validation, Spring Security, Actuator, and Spring WebSocket/STOMP.
- Maven WAR packaging and a Maven Wrapper.
- Text-file repositories under a configurable storage root; no external database is used.
- Payara deployment descriptors and a Tyrus endpoint bridge are included for the target application server.

```text
src/main/java/com/svi/
  config/             CORS, security, storage, STOMP and Payara endpoint setup
  constant/           Validation, error, and message constants
  controller/         Game and history REST controllers
  dto/                Request, response, snapshot, and event payload types
  enums/              Lobby, round, player, and event state values
  exceptions/         Domain and storage exceptions
  mapper/             Response mapping and ordered REST exception mapping
  model/              Stored history and in-memory live domain models
  realtime/           Application event to STOMP broker relay
  repository/         Storage interfaces and text-file implementations
  service/            Service interfaces and history behavior
  service/impl/       Interface implementations and facade coordination
  service/lobby/      Membership, round operations, and the live lobby registry
  util/               Validation, pagination, and storage helpers
src/main/resources/   application.properties
src/main/webapp/      WEB-INF deployment descriptors
(no test sources currently)
```

Controllers handle HTTP mapping and request validation. `LobbyServiceImpl` delegates to `LobbyMemberService` and `LobbyRoundService`, which share `LiveLobbyRegistry`. `GameRules` contains pure board-win checks; request and round-state validation stays in `LobbyRoundService`. `LobbySubscriptionAuthorizer` validates STOMP destinations and membership, while the channel interceptor routes commands. Mappers return explicit DTOs; persistence models are not public response types. `LobbyEventListener` publishes application events to `/topic/lobbies/{lobbycode}`.

## Build and execution

Requirements: JDK 25 and Maven or the included wrapper.

```shell
./mvnw clean package
java -jar target/tictactoe-spring-1.0.0.war
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package
java -jar target/tictactoe-spring-1.0.0.war
```

`clean package` compiles and packages the application; no test sources are currently present. The default servlet context path is `/tictactoe-springboot`, so the local REST base is `/tictactoe-springboot/api/v1` and STOMP handshake path is `/tictactoe-springboot/ws/v1`.

## Configuration and deployment

`application.properties` defines the context path, storage root, CORS allowlist, and Actuator exposure. Current defaults:

```properties
server.servlet.context-path=/tictactoe-springboot
tictactoe.storage.root=textdb
tictactoe.cors.allowed-origins=http://localhost:5173,http://127.0.0.1:5173
management.endpoints.web.base-path=/api/v1
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=never
```

`StorageConfig` creates `players`, `lobbies`, and `rounds` beneath the configured root. A relative path is resolved against `com.sun.aas.instanceRoot` when running in Payara, otherwise against the process working directory. Use an absolute path for a fixed location.

For Payara Server 7.2026.12 with JDK 25:

```shell
asadmin start-domain
asadmin deploy target/tictactoe-spring-1.0.0.war
```

`payara-web.xml` sets the context root and classloader policy. `beans.xml` enables CDI discovery. `web.xml` contains only the listener declaration needed to register the Tyrus-native endpoint after container initialization. `PayaraStompEndpointRegistrar` bridges that endpoint into Spring's STOMP handler; standard Spring endpoint registration is used for embedded Tomcat.

## REST API

All paths below are relative to `/api/v1`. JSON POST operations consume and produce JSON. Usernames are normalized to lowercase by the server. Lobby codes are normalized to uppercase.

| Method | Path | Request / result |
|---|---|---|
| GET | `/health` | Actuator health response; details are hidden. |
| POST | `/game/player` | `{ "username": "name" }`; creates a player record if absent. |
| POST | `/game/lobby` | `{ "playerid": "name" }`; returns lobby code, creator identity/role/slot, and initial snapshot. |
| POST | `/game/lobby/{lobbycode}/join` | `{ "playerid": "name" }`; returns assigned role, slot, and snapshot. Creator cannot join again. |
| POST | `/game/lobby/{lobbycode}/leave` | `{ "playerid": "name" }`; players close the lobby, spectators leave without closing it. |
| POST | `/game/lobby/{lobbycode}/ready` | `{ "playerid": "name", "type": "READY_TO_PLAY" }`; returns updated snapshot. |
| POST | `/game/lobby/{lobbycode}/move` | `{ "playerid": "name", "roundid": "uuid", "location": 0 }`; location is row-major `0`–`8`. |
| POST | `/game/lobby/{lobbycode}/play-again` | `{ "playerid": "name" }`; casts a rematch vote. |
| GET | `/history/players?page=1&limit=10` | Paginated usernames with recorded participation. |
| GET | `/history/players/{username}/lobbies?page=1&limit=10` | Paginated lobby codes for a player. |
| GET | `/history/lobbies?page=1&limit=10` | Paginated lobbies with recorded rounds. |
| GET | `/history/lobbies/{lobbycode}/rounds?page=1&limit=10` | Paginated round IDs. |
| GET | `/history/rounds/{roundid}?page=1&limit=10` | Paginated move records, sorted by ascending `datesave`. |

Paginated responses use `{ "list": ..., "msg": ..., "page": ..., "total": ... }`. Move records expose `playerid`, `symbol`, `location`, and `datesave`.

## Lobby and round behavior

- Create reserves an in-memory lobby and the creator's first player slot. The creator receives the initial snapshot in the create response and does not call join.
- The first distinct joining username becomes the second player; later distinct usernames become spectators. A creator or existing member cannot join the lobby a second time.
- Both assigned players must be ready before a round starts. Creator plays X and the second player plays O; X begins.
- A round is a 3×3 board with locations 0–8. The service validates membership, role, turn, round ID, board location, occupancy, and terminal state.
- A winning line or a full board ends a round. Both players voting to play again starts a new round in the same lobby. End-game voting is not part of the current API.
- A player leaving closes the lobby; a spectator leaving removes only that spectator. A lobby closure is published to its subscribers.
- Live lobbies are separate from persisted history. The first accepted move writes lobby/player association records and move history.

## WebSocket / STOMP contract

Connect to `/ws/v1` relative to the application context, then subscribe to:

```text
/topic/lobbies/{UPPERCASE_LOBBY_CODE}
```

REST owns every game action. The browser sends its `playerid` in the STOMP `CONNECT` headers, then sends protocol frames for connection and subscription management; it does not send game commands. The server validates lobby membership at `SUBSCRIBE`. The broker heartbeat interval is 10 seconds in each direction. When the last STOMP session for a member disconnects, the backend processes a leave; player departure closes the lobby and spectator departure removes that spectator. Current event types include player join, readiness, round start, move recorded, round end, rematch vote, and lobby closure. Payload fields are defined in `src/main/java/com/svi/dto/websocket/event/` and snapshot state DTOs are under `dto/websocket/state/`.

The React client builds its WebSocket URL from `VITE_WS_URL` and subscribes using the normalized lobby code.

## Text storage

The store has three directories below `tictactoe.storage.root`:

| Directory | Contents |
|---|---|
| `players/` | Username records and lobby associations |
| `lobbies/` | Lobby codes and recorded round IDs |
| `rounds/` | Move records keyed by round UUID |

Writes use repository-level file operations; there is no database transaction spanning files. Active lobby state, current board, readiness, and votes are held in process memory. History is read-only through REST once persisted.

## Tests

See the Postman collection and event guide under `postman/` for request examples. The sibling React repository's project guide is `../tictactoe-reactjs/docs/PROJECT.md` when the repositories share a parent folder.

## Current Payara sample data

The local Payara text store contains 14 lobby records for `yukiro`, `sakana`, `harry`, `jai`, `cazy`, and `katchy`. There are 67 completed rounds: 12 lobbies have five completed rounds each, and `H2UOZU` has seven. `ZWRTV2` was used to verify spectator access and has one interrupted, uncompleted round record; that lobby is closed. The frontend History view was used to verify the counts.
