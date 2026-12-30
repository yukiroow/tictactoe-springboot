package com.svi.service.impl;

import com.svi.dto.response.CreateLobbyResponse;
import com.svi.dto.response.JoinLobbyResponse;
import com.svi.enums.PlayerRole;
import com.svi.enums.PlayerSlot;
import com.svi.exceptions.InvalidRequestException;
import com.svi.mapper.MoveSnapshotMapper;
import com.svi.mapper.response.LobbySnapshotMapper;
import com.svi.repository.LobbyRepository;
import com.svi.repository.PlayerRepository;
import com.svi.repository.RoundRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LobbyServiceImplTest {
    @Test
    void creatorCannotJoinTheirOwnLobby() {
        LobbyRepository lobbyRepository = mock(LobbyRepository.class);
        when(lobbyRepository.getLobbyCodes()).thenReturn(List.of());
        LobbyServiceImpl lobbyService = new LobbyServiceImpl(
                lobbyRepository,
                mock(PlayerRepository.class),
                mock(RoundRepository.class),
                new LobbySnapshotMapper(),
                new MoveSnapshotMapper(),
                mock(ApplicationEventPublisher.class)
        );
        CreateLobbyResponse createdLobby = lobbyService.createLobby("Creator");

        assertThrows(InvalidRequestException.class,
                () -> lobbyService.joinLobby(createdLobby.getLobbyCode(), createdLobby.getPlayerId()));
    }

    @Test
    void anotherPlayerCanJoinCreatorLobby() {
        LobbyRepository lobbyRepository = mock(LobbyRepository.class);
        when(lobbyRepository.getLobbyCodes()).thenReturn(List.of());
        LobbyServiceImpl lobbyService = new LobbyServiceImpl(
                lobbyRepository,
                mock(PlayerRepository.class),
                mock(RoundRepository.class),
                new LobbySnapshotMapper(),
                new MoveSnapshotMapper(),
                mock(ApplicationEventPublisher.class)
        );
        CreateLobbyResponse createdLobby = lobbyService.createLobby("Creator");

        JoinLobbyResponse joinedLobby = lobbyService.joinLobby(createdLobby.getLobbyCode(), "Opponent");

        assertEquals(PlayerRole.PLAYER, joinedLobby.getRole());
        assertEquals(PlayerSlot.SECOND_PLAYER, joinedLobby.getSlot());
        assertEquals(2, joinedLobby.getSnapshot().getPlayers().size());
    }
}
