package com.sparkroom.core.presence;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe tracker for online usernames per room using {@link ConcurrentHashMap}.
 */
@Component
public class PresenceTracker {

    private final ConcurrentHashMap<Long, Set<String>> roomOnlineUsers = new ConcurrentHashMap<>();

    public void userJoined(Long roomId, String username) {
        roomOnlineUsers
                .computeIfAbsent(roomId, id -> ConcurrentHashMap.newKeySet())
                .add(username);
    }

    public void userLeft(Long roomId, String username) {
        roomOnlineUsers.computeIfPresent(roomId, (id, users) -> {
            users.remove(username);
            return users.isEmpty() ? null : users;
        });
    }

    public Set<String> getOnlineUsers(Long roomId) {
        Set<String> users = roomOnlineUsers.get(roomId);
        return users == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(users));
    }
}
