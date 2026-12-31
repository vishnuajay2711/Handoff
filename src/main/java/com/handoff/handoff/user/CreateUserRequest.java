package com.handoff.handoff.user;

import jakarta.validation.constraints.*;

public record CreateUserRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email String email,        // @Email checks the format
        @NotNull Role role                    // temporary: tomorrow's security work decides who may set roles
) {}