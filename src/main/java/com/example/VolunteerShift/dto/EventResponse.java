package com.example.VolunteerShift.dto;

import com.example.VolunteerShift.model.Event;
import com.example.VolunteerShift.model.EventStatus;

public record EventResponse(
        Long id,
        String title,
        String cause,
        String description,
        String organizerName,
        EventStatus status
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getCause(),
                event.getDescription(),
                event.getOrganizerName(),
                event.getStatus()
        );
    }
}
