package com.example.meetingroom.room.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record RoomRequest(
        @NotBlank String roomCode,
        @NotBlank String name,
        @Min(1) int capacity,
        String floor,
        List<String> equipment
) {
}
