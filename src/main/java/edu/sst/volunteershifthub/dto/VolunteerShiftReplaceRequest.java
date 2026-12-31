package edu.sst.volunteershifthub.dto;

import java.util.List;
import jakarta.validation.constraints.*;

public record VolunteerShiftReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String title,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> causeTags,
        Long ownerId
) {
}
