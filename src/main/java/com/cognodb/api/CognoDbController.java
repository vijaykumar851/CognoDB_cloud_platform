package com.cognodb.api;

import com.cognodb.service.CognoDbService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CognoDbController {
    private final CognoDbService service;

    public CognoDbController(CognoDbService service) { this.service = service; }

    @GetMapping("/health")
    public ApiModels.ErrorResponse health() {
        return new ApiModels.ErrorResponse("ok", "CognoDB API is healthy", Instant.now());
    }

    @GetMapping("/workspaces")
    public List<ApiModels.Workspace> workspaces() { return service.listWorkspaces(); }

    @PostMapping("/workspaces")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiModels.Workspace createWorkspace(@Valid @RequestBody ApiModels.CreateNamedResource request) {
        return service.createWorkspace(request.name(), request.slug());
    }

    @GetMapping("/workspaces/{workspaceId}/databases")
    public List<ApiModels.Database> databases(@PathVariable UUID workspaceId) { return service.listDatabases(workspaceId); }

    @PostMapping("/workspaces/{workspaceId}/databases")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiModels.Database createDatabase(@PathVariable UUID workspaceId, @Valid @RequestBody ApiModels.CreateNamedResource request) {
        return service.createDatabase(workspaceId, request.name(), request.slug());
    }

    @GetMapping("/databases/{databaseId}/collections")
    public List<ApiModels.Collection> collections(@PathVariable UUID databaseId) { return service.listCollections(databaseId); }

    @PostMapping("/databases/{databaseId}/collections")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiModels.Collection createCollection(@PathVariable UUID databaseId, @Valid @RequestBody ApiModels.CreateCollection request) {
        return service.createCollection(databaseId, request.name());
    }

    @GetMapping("/collections/{collectionId}/documents")
    public List<ApiModels.Document> documents(@PathVariable UUID collectionId) { return service.listDocuments(collectionId); }

    @PostMapping("/collections/{collectionId}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiModels.Document createDocument(@PathVariable UUID collectionId, @RequestBody JsonNode data) {
        JsonNode documentData = validateDocumentPayload(data);
        return service.createDocument(collectionId, documentData);
    }

    @GetMapping("/collections/{collectionId}/documents/{documentId}")
    public ApiModels.Document document(@PathVariable UUID collectionId, @PathVariable UUID documentId) {
        return service.getDocument(collectionId, documentId);
    }

    @DeleteMapping("/collections/{collectionId}/documents/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocument(@PathVariable UUID collectionId, @PathVariable UUID documentId) {
        service.deleteDocument(collectionId, documentId);
    }

    private JsonNode validateDocumentPayload(JsonNode data) {
        if (data == null || data.isNull() || !data.isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document payload must be a JSON object");
        }
        return data;
    }
}
