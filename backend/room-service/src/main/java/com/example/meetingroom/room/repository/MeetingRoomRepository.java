package com.example.meetingroom.room.repository;

import com.example.meetingroom.room.entity.MeetingRoom;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {
    Optional<MeetingRoom> findByRoomCode(String roomCode);

    boolean existsByRoomCode(String roomCode);

    List<MeetingRoom> findByActiveTrue();
}
