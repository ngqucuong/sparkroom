package com.sparkroom.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class RoomDtos {

    private RoomDtos() {
        // Chặn tạo object từ class tiện ích này
    }

    public record CreateRoomRequest(
            @NotBlank(message = "Tên phòng không được để trống")
            @Size(max = 120, message = "Tên phòng tối đa 120 ký tự")
            String name,

            @Size(max = 100, message = "Mật khẩu phòng tối đa 100 ký tự")
            String password // có thể để trống/null nếu là phòng công khai
    ) {}

    public record JoinRoomRequest(
            @Size(max = 100, message = "Mật khẩu phòng tối đa 100 ký tự")
            String password
    ) {}

    public record RoomResponse(
            Long id,
            String code,
            String name,
            RoomType type,
            boolean hasPassword,
            Long ownerId,
            long memberCount,
            Instant createdAt
    ) {
        public static RoomResponse from(Room room, long memberCount) {
            return new RoomResponse(
                    room.getId(),
                    room.getCode(),
                    room.getName(),
                    room.getType(),
                    room.getPasswordHash() != null,
                    room.getOwnerId(),
                    memberCount,
                    room.getCreatedAt()
            );
        }
    }
}