package edu.sst.volunteershifthub.dto;

import java.util.List;

public record VolunteerShiftReplaceRequest(
        String title,
        String description,
        List<String> causeTags,
        Long ownerId
) {
}
