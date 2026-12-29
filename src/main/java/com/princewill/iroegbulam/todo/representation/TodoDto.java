package com.princewill.iroegbulam.todo.representation;

import com.princewill.iroegbulam.todo.entity.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record TodoDto(
    @Schema(description = "Generated todo identifier", accessMode = Schema.AccessMode.READ_ONLY, example = "550e8400-e29b-41d4-a716-446655440000")
    UUID id,
    @Schema(description = "Todo title", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255, example = "Write documentation")
    @NotBlank(message = "title is required")
        @Size(max = 255, message = "title must be at most 255 characters")
    String title,
    @Schema(description = "Optional todo description", maxLength = 255, example = "Document the Todo API")
    @Size(max = 255, message = "description must be at most 255 characters")
    String description,
    @Schema(description = "Creation time in ISO-8601 UTC format", accessMode = Schema.AccessMode.READ_ONLY, example = "2026-12-29T10:00:00Z")
    Instant createdAt,
    @Schema(description = "Last update time in ISO-8601 UTC format", accessMode = Schema.AccessMode.READ_ONLY, example = "2026-12-29T10:05:00Z")
    Instant updatedAt,
    @Schema(description = "Todo status; defaults to PENDING when omitted", example = "PENDING")
    TodoStatus status) {}
