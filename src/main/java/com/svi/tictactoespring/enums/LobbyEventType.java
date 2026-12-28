package com.svi.tictactoespring.enums;

public enum LobbyEventType {
    JOINED,
    PLAYER_JOINED,
    PLAYER_DISCONNECTED,
    PLAYER_RECONNECTED,
    PLAYER_READY,
    ROUND_STARTED,
    MOVE_RECORDED,
    ROUND_ENDED,
    PLAY_AGAIN_VOTE,
    END_GAME_VOTE,
    LOBBY_CLOSED,
    ERROR
}
