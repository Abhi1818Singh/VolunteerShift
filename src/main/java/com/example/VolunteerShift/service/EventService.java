package com.example.VolunteerShift.service;

import com.example.VolunteerShift.dto.CreateEventRequest;
import com.example.VolunteerShift.dto.EventResponse;
import com.example.VolunteerShift.model.Event;
import com.example.VolunteerShift.model.EventStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EventService {

    private final Map<Long, Event> events = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public EventService() {
        // Sample in-memory data so GET /api/events has something right away
        saveSample("Riverside Park Cleanup", "cleanup", "Trash collection along the river trail", "Green City Org", EventStatus.PUBLISHED);
        saveSample("Community Food Drive", "hunger", "Sort and pack donated groceries", "Helping Hands", EventStatus.DRAFT);
    }

    public EventResponse createEvent(CreateEventRequest request) {
        if (request == null || isBlank(request.title()) || isBlank(request.cause())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title and cause are required");
        }

        long id = idGenerator.getAndIncrement();
        Event event = new Event(
                id,
                request.title().trim(),
                request.cause().trim(),
                request.description(),
                isBlank(request.organizerName()) ? "Anonymous Organizer" : request.organizerName().trim(),
                EventStatus.DRAFT
        );
        events.put(id, event);
        return EventResponse.from(event);
    }

    public List<EventResponse> getEvents(String cause) {
        return events.values().stream()
                .filter(event -> isBlank(cause) || event.getCause().equalsIgnoreCase(cause.trim()))
                .map(EventResponse::from)
                .toList();
    }

    public EventResponse getEventById(Long id) {
        return EventResponse.from(findOrThrow(id));
    }

    public EventResponse publishEvent(Long id) {
        Event event = findOrThrow(id);
        if (event.getStatus() == EventStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is already published");
        }
        event.setStatus(EventStatus.PUBLISHED);
        return EventResponse.from(event);
    }

    private Event findOrThrow(Long id) {
        Event event = events.get(id);
        if (event == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id);
        }
        return event;
    }

    private void saveSample(String title, String cause, String description, String organizerName, EventStatus status) {
        long id = idGenerator.getAndIncrement();
        events.put(id, new Event(id, title, cause, description, organizerName, status));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
