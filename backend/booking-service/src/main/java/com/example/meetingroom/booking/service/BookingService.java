package com.example.meetingroom.booking.service;

import com.example.meetingroom.booking.dto.BookingRequest;
import com.example.meetingroom.booking.entity.Booking;
import com.example.meetingroom.booking.entity.BookingStatus;
import com.example.meetingroom.booking.repository.BookingRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public List<Booking> findEmployeeBookings(String employeeCode) {
        return bookingRepository.findByEmployeeCodeAndStatus(employeeCode, BookingStatus.CONFIRMED);
    }

    public Booking create(BookingRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        boolean hasConflict = bookingRepository
                .existsByRoomCodeAndMeetingDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        request.roomCode(),
                        request.meetingDate(),
                        BookingStatus.CONFIRMED,
                        request.endTime(),
                        request.startTime()
                );

        if (hasConflict) {
            throw new IllegalArgumentException("Room is already booked for the selected time");
        }

        Booking booking = new Booking();
        booking.setRoomCode(request.roomCode());
        booking.setEmployeeCode(request.employeeCode());
        booking.setMeetingDate(request.meetingDate());
        booking.setStartTime(request.startTime());
        booking.setEndTime(request.endTime());
        booking.setPurpose(request.purpose());
        return bookingRepository.save(booking);
    }

    public Booking cancel(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }
}
