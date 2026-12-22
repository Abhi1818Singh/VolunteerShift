package edu.sst.volunteershifthub.dto;

import java.util.List;

public record OrganizerProfileReplaceRequest(
        String organizationName,
        String email,
        String mission,
        List<String> causes
) {
}
