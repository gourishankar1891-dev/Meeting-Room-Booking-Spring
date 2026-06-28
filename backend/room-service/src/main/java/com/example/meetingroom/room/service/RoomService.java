package com.example.meetingroom.room.service;

import com.example.meetingroom.room.dto.RoomRequest;
import com.example.meetingroom.room.entity.MeetingRoom;
import com.example.meetingroom.room.repository.MeetingRoomRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RoomService {
    private final MeetingRoomRepository meetingRoomRepository;

    public RoomService(MeetingRoomRepository meetingRoomRepository) {
        this.meetingRoomRepository = meetingRoomRepository;
    }

    public List<MeetingRoom> findActiveRooms() {
        return meetingRoomRepository.findByActiveTrue();
    }

    public MeetingRoom findByCode(String roomCode) {
        return meetingRoomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));
    }

    public MeetingRoom create(RoomRequest request) {
        if (meetingRoomRepository.existsByRoomCode(request.roomCode())) {
            throw new IllegalArgumentException("Room code already exists");
        }

        MeetingRoom room = new MeetingRoom();
        room.setRoomCode(request.roomCode());
        room.setName(request.name());
        room.setCapacity(request.capacity());
        room.setFloor(request.floor());
        room.setEquipment(request.equipment() == null ? new ArrayList<>() : request.equipment());
        return meetingRoomRepository.save(room);
    }

    public void deactivate(Long id) {
        MeetingRoom room = meetingRoomRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        room.setActive(false);
        meetingRoomRepository.save(room);
    }
}
