package edu.sst.volunteershifthub.dto;

import java.util.List;

public record OrganizerProfilePatchRequest(
        String organizationName,
        String email,
        String mission,
        List<String> causes
) {
}
