package org.memoryextension.logdb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Schema(description = "Log entry data transfer object")
public record LogDto(
    @Schema(description = "Application name", example = "logdb", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank @Size(max = 128)
    String app,

    @Schema(description = "Session start time in ISO-8601 format", example = "2025-01-15T10:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    Instant sessionStartTime,

    @Schema(description = "Username", example = "alice", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank @Size(max = 64)
    String user
) {
}
