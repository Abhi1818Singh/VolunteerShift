package edu.sst.volunteershifthub.dto;

import java.util.List;
import jakarta.validation.constraints.*;

public record OrganizerProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String organizationName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String mission,
        List<@NotBlank @Size(min = 1, max = 40) String> causes
) {
}
