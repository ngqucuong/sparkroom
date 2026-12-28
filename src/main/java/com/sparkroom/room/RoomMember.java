package com.sparkroom.room;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "room_members")
public class RoomMember {

    @EmbeddedId
    private RoomMemberId id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected RoomMember() {
    }

    public RoomMember(Long roomId, Long userId, RoomRole role) {
        this.id = new RoomMemberId(roomId, userId);
        this.role = role;
    }

    @PrePersist
    protected void onCreate() {
        if (this.joinedAt == null) {
            this.joinedAt = Instant.now();
        }
    }

    public RoomMemberId getId() { return id; }
    public RoomRole getRole() { return role; }
    public Instant getJoinedAt() { return joinedAt; }
}