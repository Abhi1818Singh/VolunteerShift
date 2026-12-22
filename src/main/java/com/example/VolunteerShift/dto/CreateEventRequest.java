package com.example.VolunteerShift.dto;

public record CreateEventRequest(
        String title,
        String cause,
        String description,
        String organizerName
) {
}
