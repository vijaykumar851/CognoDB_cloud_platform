package com.cognodb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
class CognoDbApiTest {
    @Autowired MockMvc mvc;

    @Test
    void createsWorkspaceDatabaseCollectionAndDocument() throws Exception {
        String workspace = mvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Analytics\",\"slug\":\"analytics\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String workspaceId = com.jayway.jsonpath.JsonPath.read(workspace, "$.id");

        String database = mvc.perform(post("/api/v1/workspaces/" + workspaceId + "/databases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Events\",\"slug\":\"events\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String databaseId = com.jayway.jsonpath.JsonPath.read(database, "$.id");

        String collection = mvc.perform(post("/api/v1/databases/" + databaseId + "/collections")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"sessions\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String collectionId = com.jayway.jsonpath.JsonPath.read(collection, "$.id");

        mvc.perform(post("/api/v1/collections/" + collectionId + "/documents")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"userId\":\"u-1\",\"active\":true}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.userId").value("u-1"));

        mvc.perform(get("/api/v1/collections/" + collectionId + "/documents"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void rejectsUnknownParentAndInvalidWorkspace() throws Exception {
        mvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"slug\":\"bad\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/workspaces/00000000-0000-0000-0000-000000000001/databases"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateSlugsAndNonObjectDocuments() throws Exception {
        mvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alpha\",\"slug\":\"alpha\"}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bravo\",\"slug\":\"alpha\"}"))
                .andExpect(status().isConflict());

        String workspace = mvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Gamma\",\"slug\":\"gamma\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String workspaceId = com.jayway.jsonpath.JsonPath.read(workspace, "$.id");

        String database = mvc.perform(post("/api/v1/workspaces/" + workspaceId + "/databases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Orders\",\"slug\":\"orders\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String databaseId = com.jayway.jsonpath.JsonPath.read(database, "$.id");

        String collection = mvc.perform(post("/api/v1/databases/" + databaseId + "/collections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"items\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String collectionId = com.jayway.jsonpath.JsonPath.read(collection, "$.id");

        mvc.perform(post("/api/v1/collections/" + collectionId + "/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"not\",\"an\",\"object\"]"))
                .andExpect(status().isBadRequest());
    }
}
