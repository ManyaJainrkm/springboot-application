package com.java.spring_boot_project.grievance;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
class GrievanceApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    GrievanceRepository repository;

    @BeforeEach
    void clear() {
        repository.deleteAll();
    }

    private String file(String category) throws Exception {
        String body = mvc.perform(post("/api/grievances").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"%s\",\"description\":\"Broken\",\"ward\":\"Ward 4\"}".formatted(category)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions move(String id, String target) throws Exception {
        return mvc.perform(patch("/api/grievances/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + target + "\"}"));
    }

    @Test
    void grievanceGoesFromFiledToClosed() throws Exception {
        String id = file("Streetlight");
        for (String target : new String[] {"ASSIGNED", "RESOLVED", "CLOSED"}) {
            move(id, target).andExpect(status().isOk()).andExpect(jsonPath("$.status").value(target));
        }
        mvc.perform(get("/api/grievances/" + id)).andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void illegalMoveIsAConflictAndIsNotSaved() throws Exception {
        String id = file("Streetlight");
        move(id, "CLOSED").andExpect(status().isConflict()).andExpect(jsonPath("$.detail", containsString("OPEN to CLOSED")));
        mvc.perform(get("/api/grievances/" + id)).andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void invalidRequestNamesEachBadField() throws Exception {
        mvc.perform(post("/api/grievances").contentType(MediaType.APPLICATION_JSON).content("{\"category\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").exists())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.ward").exists());
    }

    @Test
    void searchFiltersByStatusAndPages() throws Exception {
        file("Water");
        move(file("Roads"), "ASSIGNED");
        file("Waste");
        mvc.perform(get("/api/grievances?status=OPEN&size=1"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void unknownGrievanceIsNotFound() throws Exception {
        mvc.perform(get("/api/grievances/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void probesAndMetricsAreExposed() throws Exception {
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isOk())
                .andExpect(content().string(containsString("jvm_memory_used_bytes")));
    }
}
