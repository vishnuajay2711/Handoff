package com.handoff.handoff.incident;

import jakarta.validation.constraints.NotNull;

public record AssignRequest(@NotNull Long assigneeId) {}