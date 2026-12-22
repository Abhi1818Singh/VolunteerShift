package com.example.VolunteerShift.model;

public class Event {

    private final Long id;
    private final String title;
    private final String cause;
    private final String description;
    private final String organizerName;
    private EventStatus status;

    public Event(Long id, String title, String cause, String description, String organizerName, EventStatus status) {
        this.id = id;
        this.title = title;
        this.cause = cause;
        this.description = description;
        this.organizerName = organizerName;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCause() {
        return cause;
    }

    public String getDescription() {
        return description;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }
}
