# STOMP event checks

The HTTP collection is `tictactoe-spring.postman_collection.json`. Postman's exported HTTP collection format does not store raw WebSocket requests, so use the separate WebSocket request in Postman for this event flow. The deployed Payara endpoint accepts the STOMP frames over a WebSocket connection without requesting a WebSocket subprotocol.

The collection's `Current sample data` folder checks the 14 lobby records created through the frontend. The project guide records the completed-round count and the interrupted spectator-test record.

## Connect and subscribe

Create a Postman WebSocket request to:

```text
ws://localhost:8080/tictactoe-springboot/ws/v1
```

Send this STOMP frame, terminated by a NUL byte:

```text
CONNECT
accept-version:1.2
heart-beat:10000,10000
playerid:{{username}}

<NUL>
```

Expect a `CONNECTED` frame with `version:1.2`. Then subscribe to the lobby topic using the actual lobby code:

```text
SUBSCRIBE
id:lobby-a
destination:/topic/lobbies/{{lobbyCode}}
ack:auto

<NUL>
```

Replace `<NUL>` with byte `0x00`; it is the STOMP frame terminator. REST calls remain the only supported game actions.

## Event matrix

Subscribe before triggering the REST action so the event is observed.

| Event | Trigger | Expected payload fields |
|---|---|---|
| `PLAYER_JOINED` | POST `/game/lobby/{lobbycode}/join` for a new username | `type`, `lobbycode`, `roundid`, `playerid`, `role`, `slot` |
| `PLAYER_READY` | POST `/game/lobby/{lobbycode}/ready` with `READY_TO_PLAY` | `type`, `lobbycode`, `roundid`, `playerid`, `ready` |
| `ROUND_STARTED` | The second player becomes ready, or both players vote play-again | `type`, `lobbycode`, `roundid`, `players`, empty `board`, `turn` |
| `MOVE_RECORDED` | POST `/game/lobby/{lobbycode}/move` accepted by REST | `type`, `lobbycode`, `roundid`, `move`, updated `board`, `turn`, `roundstate` |
| `ROUND_ENDED` | An accepted move wins or fills the board | `type`, `lobbycode`, `roundid`, `winner`, `draw`, final `board` |
| `PLAY_AGAIN_VOTE` | POST `/game/lobby/{lobbycode}/play-again` | `type`, `lobbycode`, prior `roundid`, `playerid`, `voted` |
| `LOBBY_CLOSED` | Creator/second player POSTs `/leave` | `type`, `lobbycode`, current `roundid` or `null`, `reason` (`PLAYER_LEFT`) |

`PLAYER_READY` is sent before `ROUND_STARTED`. A winning/draw move sends `MOVE_RECORDED` before `ROUND_ENDED`. Duplicate join requests are rejected and do not emit `PLAYER_JOINED`. A spectator leave does not emit `LOBBY_CLOSED`. When the last STOMP session for a member disconnects, the backend processes that member's leave; player departure closes the lobby.

## Scenario

1. In the HTTP collection, create two players, create a lobby, and subscribe as the creator using the creator's `playerid` CONNECT header.
2. The second player joins over REST, then connects with their `playerid` header and subscribes. The creator receives `PLAYER_JOINED`; the second player gets the join snapshot. Join a spectator the same way and expect the existing subscriber to receive `PLAYER_JOINED` with `role:SPECTATOR` and `slot:null`.
3. Ready the creator. Expect `PLAYER_READY` and no round start yet. Ready the second player. Expect `PLAYER_READY`, then `ROUND_STARTED`.
4. Submit moves `X:0, O:3, X:1, O:4, X:2`. Expect five `MOVE_RECORDED` events and `ROUND_ENDED` with `winner:X` and `draw:false`.
5. Have both players vote to play again. Expect two `PLAY_AGAIN_VOTE` events and then `ROUND_STARTED` with a new round UUID.
6. Submit moves `X:0, O:4, X:8, O:2, X:6, O:3, X:5, O:7, X:1`. Expect nine `MOVE_RECORDED` events and `ROUND_ENDED` with `winner:null` and `draw:true`.
7. Have a player POST `/leave`. Expect `LOBBY_CLOSED` with `reason:PLAYER_LEFT`.
8. Repeat in a second lobby while a second Postman WebSocket request subscribes only to that lobby. Confirm neither subscriber receives events for the other lobby.
