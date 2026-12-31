package com.handoff.handoff.incident;

import jakarta.validation.constraints.*;

public record IncidentRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull Severity severity
) {}