package com.svi.realtime;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LobbyStompSessionRegistry {
    private final ConcurrentMap<String, Set<String>> sessionsByMember = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Set<String>> membersBySession = new ConcurrentHashMap<>();

    public synchronized void register(String sessionId, String playerId, String lobbyCode) {
        String memberKey = playerId + "-" + lobbyCode;
        sessionsByMember.computeIfAbsent(memberKey, ignored -> ConcurrentHashMap.newKeySet()).add(sessionId);
        membersBySession.computeIfAbsent(sessionId, ignored -> ConcurrentHashMap.newKeySet()).add(memberKey);
    }

    public synchronized Set<String> removeSession(String sessionId) {
        Set<String> memberKeys = membersBySession.remove(sessionId);
        if (memberKeys == null) {
            return Set.of();
        }

        Set<String> disconnectedMembers = new HashSet<>();
        for (String memberKey : memberKeys) {
            Set<String> sessions = sessionsByMember.get(memberKey);
            if (sessions != null) {
                sessions.remove(sessionId);
                if (sessions.isEmpty() && sessionsByMember.remove(memberKey, sessions)) {
                    disconnectedMembers.add(memberKey);
                }
            }
        }
        return disconnectedMembers;
    }
}
