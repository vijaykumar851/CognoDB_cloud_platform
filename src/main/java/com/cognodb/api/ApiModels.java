package com.cognodb.api;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

public final class ApiModels {
    private ApiModels() { }

    public record Workspace(UUID id, String name, String slug, Instant createdAt) { }
    public record Database(UUID id, UUID workspaceId, String name, String slug, Instant createdAt) { }
    public record Collection(UUID id, UUID databaseId, String name, Instant createdAt) { }
    public record Document(UUID id, UUID collectionId, JsonNode data, Instant createdAt, Instant updatedAt) { }
    public record CreateNamedResource(@NotBlank String name, @NotBlank String slug) { }
    public record CreateCollection(@NotBlank String name) { }
    public record ErrorResponse(String code, String message, Instant timestamp) { }
}
