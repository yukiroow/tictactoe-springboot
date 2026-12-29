package com.svi.tictactoespring.mapper.response;

import com.svi.tictactoespring.dto.websocket.state.LobbySnapshot;
import com.svi.tictactoespring.dto.websocket.state.PlayerSnapshot;
import com.svi.tictactoespring.model.live.LiveLobby;
import com.svi.tictactoespring.model.live.LiveRound;
import com.svi.tictactoespring.model.live.LobbyMember;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class LobbySnapshotMapper {
    public LobbySnapshot toSnapshot(LiveLobby lobby) {
        List<PlayerSnapshot> players = new ArrayList<>();
        LiveRound round = lobby.getActiveRound();
        players.add(toPlayerSnapshot(lobby.getCreator(), round));

        LobbyMember secondPlayer = lobby.getSecondPlayer();
        if (secondPlayer != null) {
            players.add(toPlayerSnapshot(secondPlayer, round));
        }

        lobby.getSpectators().values().stream()
                .sorted(Comparator.comparing(LobbyMember::getPlayerId))
                .map(member -> toPlayerSnapshot(member, round))
                .forEach(players::add);

        return new LobbySnapshot(
                lobby.getState(),
                players,
                round == null ? null : round.getRoundId(),
                round == null ? null : round.getBoard().getCells(),
                round == null ? null : round.getTurn(),
                round == null ? null : round.getState(),
                round == null ? null : round.getWinner(),
                round == null ? null : round.isDraw()
        );
    }

    private PlayerSnapshot toPlayerSnapshot(LobbyMember member, LiveRound round) {
        return new PlayerSnapshot(
                member.getPlayerId(),
                member.getRole(),
                member.getSlot(),
                member.isReady(),
                member.isPlayAgainVote(),
                member.isEndGameVote(),
                round == null ? null : round.getPlayerSymbols().get(member.getPlayerId())
        );
    }
}
