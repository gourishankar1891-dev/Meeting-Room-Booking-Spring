package com.example.meetingroom.booking.controller;

import com.example.meetingroom.booking.dto.BookingRequest;
import com.example.meetingroom.booking.entity.Booking;
import com.example.meetingroom.booking.service.BookingService;
import com.example.meetingroom.common.dto.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResponse<List<Booking>> getBookings() {
        return ApiResponse.success("Bookings loaded", bookingService.findAll());
    }

    @GetMapping("/employee/{employeeCode}")
    public ApiResponse<List<Booking>> getEmployeeBookings(@PathVariable String employeeCode) {
        return ApiResponse.success("Employee bookings loaded", bookingService.findEmployeeBookings(employeeCode));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Booking> createBooking(@Valid @RequestBody BookingRequest request) {
        return ApiResponse.success("Booking created", bookingService.create(request));
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<Booking> cancelBooking(@PathVariable Long id) {
        return ApiResponse.success("Booking cancelled", bookingService.cancel(id));
    }
}
