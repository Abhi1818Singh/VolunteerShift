package edu.sst.volunteershifthub.dto;

import java.util.List;

public record VolunteerShiftPatchRequest(
        String title,
        String description,
        List<String> causeTags,
        Long ownerId
) {
}
