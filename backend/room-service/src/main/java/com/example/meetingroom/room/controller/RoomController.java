package com.example.meetingroom.room.controller;

import com.example.meetingroom.common.dto.ApiResponse;
import com.example.meetingroom.room.dto.RoomRequest;
import com.example.meetingroom.room.entity.MeetingRoom;
import com.example.meetingroom.room.service.RoomService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ApiResponse<List<MeetingRoom>> getRooms() {
        return ApiResponse.success("Rooms loaded", roomService.findActiveRooms());
    }

    @GetMapping("/{roomCode}")
    public ApiResponse<MeetingRoom> getRoom(@PathVariable String roomCode) {
        return ApiResponse.success("Room loaded", roomService.findByCode(roomCode));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MeetingRoom> createRoom(@Valid @RequestBody RoomRequest request) {
        return ApiResponse.success("Room created", roomService.create(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deactivateRoom(@PathVariable Long id) {
        roomService.deactivate(id);
        return ApiResponse.success("Room deactivated", null);
    }
}
