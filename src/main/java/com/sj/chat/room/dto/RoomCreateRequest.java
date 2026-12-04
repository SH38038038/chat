package com.sj.chat.room.dto;

import java.util.List;

import org.springframework.util.StringUtils;

import com.sj.chat.room.RoomType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoomCreateRequest(
    @NotNull RoomType type,
    @Size(max = 100) String roomName,
    @Size(max = 100) List<String> members
) {
    public RoomCreateRequest {
        roomName = StringUtils.hasText(roomName) ? roomName.strip() : null;
        members = members == null ? List.of() : members;
    }
}
