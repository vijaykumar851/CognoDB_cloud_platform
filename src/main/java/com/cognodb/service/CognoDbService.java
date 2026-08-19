package com.cognodb.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cognodb.api.ApiModels;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class CognoDbService {
    private final ConcurrentHashMap<UUID, ApiModels.Workspace> workspaces = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ApiModels.Database> databases = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ApiModels.Collection> collections = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, CopyOnWriteArrayList<ApiModels.Document>> documents = new ConcurrentHashMap<>();

    public List<ApiModels.Workspace> listWorkspaces() {
        return workspaces.values().stream()
                .sorted(Comparator.comparing(ApiModels.Workspace::createdAt).thenComparing(ApiModels.Workspace::name))
                .toList();
    }

    public ApiModels.Workspace createWorkspace(String name, String slug) {
        requireUniqueWorkspaceSlug(slug);
        ApiModels.Workspace workspace = new ApiModels.Workspace(UUID.randomUUID(), name, slug, Instant.now());
        workspaces.put(workspace.id(), workspace);
        return workspace;
    }

    public List<ApiModels.Database> listDatabases(UUID workspaceId) {
        requireWorkspace(workspaceId);
        return databases.values().stream()
                .filter(item -> item.workspaceId().equals(workspaceId))
                .sorted(Comparator.comparing(ApiModels.Database::createdAt).thenComparing(ApiModels.Database::name))
                .toList();
    }

    public ApiModels.Database createDatabase(UUID workspaceId, String name, String slug) {
        requireWorkspace(workspaceId);
        requireUniqueDatabaseSlug(workspaceId, slug);
        ApiModels.Database database = new ApiModels.Database(UUID.randomUUID(), workspaceId, name, slug, Instant.now());
        databases.put(database.id(), database);
        return database;
    }

    public List<ApiModels.Collection> listCollections(UUID databaseId) {
        requireDatabase(databaseId);
        return collections.values().stream()
                .filter(item -> item.databaseId().equals(databaseId))
                .sorted(Comparator.comparing(ApiModels.Collection::createdAt).thenComparing(ApiModels.Collection::name))
                .toList();
    }

    public ApiModels.Collection createCollection(UUID databaseId, String name) {
        requireDatabase(databaseId);
        requireUniqueCollectionName(databaseId, name);
        ApiModels.Collection collection = new ApiModels.Collection(UUID.randomUUID(), databaseId, name, Instant.now());
        collections.put(collection.id(), collection);
        documents.put(collection.id(), new CopyOnWriteArrayList<>());
        return collection;
    }

    public List<ApiModels.Document> listDocuments(UUID collectionId) {
        requireCollection(collectionId);
        return List.copyOf(documents.get(collectionId));
    }

    public ApiModels.Document createDocument(UUID collectionId, JsonNode data) {
        requireCollection(collectionId);
        Instant now = Instant.now();
        ApiModels.Document document = new ApiModels.Document(UUID.randomUUID(), collectionId, data, now, now);
        documents.get(collectionId).add(document);
        return document;
    }

    public ApiModels.Document getDocument(UUID collectionId, UUID documentId) {
        return listDocuments(collectionId).stream().filter(item -> item.id().equals(documentId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
    }

    public void deleteDocument(UUID collectionId, UUID documentId) {
        requireCollection(collectionId);
        boolean removed = documents.get(collectionId).removeIf(item -> item.id().equals(documentId));
        if (!removed) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
    }

    private void requireWorkspace(UUID id) {
        if (!workspaces.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Workspace not found");
    }

    private void requireDatabase(UUID id) {
        if (!databases.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Database not found");
    }

    private void requireCollection(UUID id) {
        if (!collections.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Collection not found");
    }

    private void requireUniqueWorkspaceSlug(String slug) {
        boolean exists = workspaces.values().stream().anyMatch(item -> item.slug().equalsIgnoreCase(slug));
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "Workspace slug already exists");
    }

    private void requireUniqueDatabaseSlug(UUID workspaceId, String slug) {
        boolean exists = databases.values().stream()
                .anyMatch(item -> item.workspaceId().equals(workspaceId) && item.slug().equalsIgnoreCase(slug));
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "Database slug already exists in workspace");
    }

    private void requireUniqueCollectionName(UUID databaseId, String name) {
        boolean exists = collections.values().stream()
                .anyMatch(item -> item.databaseId().equals(databaseId) && item.name().equalsIgnoreCase(name));
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "Collection name already exists in database");
    }
}
