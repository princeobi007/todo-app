package com.princewill.iroegbulam.todo;

import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.princewill.iroegbulam.todo.repository.TodoRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TodoControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private TodoRepository todoRepository;

  @Autowired private ObjectMapper objectMapper;

  @BeforeEach
  void clearTodos() {
    todoRepository.deleteAll();
  }

  @Test
  void supportsTodoCrudOperations() throws Exception {
    MvcResult createResult =
        mockMvc
            .perform(
                post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"title":"Write tests","description":"Exercise the todo API"}
                        """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.title").value("Write tests"))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andReturn();

    String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

    mockMvc
        .perform(get("/api/todos/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.description").value("Exercise the todo API"));

    mockMvc
        .perform(get("/api/todos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(id));

    mockMvc
        .perform(
            put("/api/todos/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"Tests complete","description":"CRUD is covered","status":"COMPLETED"}
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Tests complete"))
        .andExpect(jsonPath("$.status").value("COMPLETED"));

    mockMvc.perform(delete("/api/todos/{id}", id)).andExpect(status().isNoContent());
    mockMvc.perform(get("/api/todos/{id}", id)).andExpect(status().isNotFound());
  }

  @Test
  void rejectsBlankTitleWithFieldError() throws Exception {
    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"   \",\"description\":\"some details\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.errors.title").value("title is required"));
  }

  @Test
  void rejectsDescriptionLongerThan255Characters() throws Exception {
    String description = "x".repeat(256);
    String requestBody =
        objectMapper.writeValueAsString(
            java.util.Map.of("title", "Valid title", "description", description));

    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors", hasKey("description")))
        .andExpect(jsonPath("$.errors.description").value("description must be at most 255 characters"));
  }

  @Test
  void rejectsUnsupportedStatusWithClearBadRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Valid title\",\"status\":\"UNKNOWN\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(
            jsonPath("$.message")
                .value("Request body contains invalid JSON or an unsupported value"));
  }
}
