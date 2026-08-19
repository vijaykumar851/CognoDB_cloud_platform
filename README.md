# CognoDB API

A runnable Spring Boot REST API for the CognoDB cloud platform.

## Run

```powershell
mvn spring-boot:run
```

The service listens on `http://localhost:8080`.

## API surface

- `GET /api/v1/health`
- `GET|POST /api/v1/workspaces`
- `GET|POST /api/v1/workspaces/{workspaceId}/databases`
- `GET|POST /api/v1/databases/{databaseId}/collections`
- `GET|POST /api/v1/collections/{collectionId}/documents`
- `GET|DELETE /api/v1/collections/{collectionId}/documents/{documentId}`

Create documents with any JSON object as the request body. The current repository is in-memory so the service is easy to run locally; the repository interface is the persistence seam for a database adapter.
