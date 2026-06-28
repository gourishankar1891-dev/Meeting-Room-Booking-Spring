package com.example.meetingroom.booking.repository;

import com.example.meetingroom.booking.entity.Booking;
import com.example.meetingroom.booking.entity.BookingStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByEmployeeCodeAndStatus(String employeeCode, BookingStatus status);

    boolean existsByRoomCodeAndMeetingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            String roomCode,
            LocalDate meetingDate,
            BookingStatus status,
            LocalTime endTime,
            LocalTime startTime
    );
}
