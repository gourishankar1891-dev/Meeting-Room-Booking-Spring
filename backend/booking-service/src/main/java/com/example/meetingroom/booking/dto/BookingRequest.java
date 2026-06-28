package com.example.meetingroom.booking.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(
        @NotBlank String roomCode,
        @NotBlank String employeeCode,
        @FutureOrPresent @NotNull LocalDate meetingDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotBlank String purpose
) {
}
