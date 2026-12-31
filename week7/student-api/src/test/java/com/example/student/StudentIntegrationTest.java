package com.example.student;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void clearStorage() {
        repository.deleteAll();
    }

    private Map<String, Object> student(Object name, Object age, Object email) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("age", age);
        body.put("email", email);
        return body;
    }

    private ResultActions create(Map<String, Object> body) throws Exception {
        return mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)));
    }

    private long createValid(String email) throws Exception {
        String json = create(student("John", 20, email))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("id").asLong();
    }

    private String storage() throws Exception {
        return mapper.writeValueAsString(repository.findAll());
    }

    private void assertRejected(Map<String, Object> body, int expectedStatus) throws Exception {
        createValid("existing@example.com");
        String before = storage();
        create(body).andExpect(status().is(expectedStatus));
        assertEquals(before, storage());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 30})
    @DisplayName("RULE-001: Accept name of 3 and 30 characters")
    void acceptsNameBoundaries(int length) throws Exception {
        create(student("a".repeat(length), 20, "a@example.com")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "ab", "abcdefghijabcdefghijabcdefghija"})
    @DisplayName("RULE-001: Reject missing name or name outside 3-30 characters")
    void rejectsInvalidName(String name) throws Exception {
        assertRejected(student(name, 20, "a@example.com"), 400);
    }

    @ParameterizedTest
    @ValueSource(ints = {18, 60})
    @DisplayName("RULE-002: Accept age 18 and 60")
    void acceptsAgeBoundaries(int age) throws Exception {
        create(student("John", age, "a@example.com")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(ints = {17, 61})
    @DisplayName("RULE-002: Reject age 17 and 61")
    void rejectsAgeOutsideRange(int age) throws Exception {
        assertRejected(student("John", age, "a@example.com"), 400);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"plainaddress", "john@", "@example.com"})
    @DisplayName("RULE-003: Reject missing or invalid email")
    void rejectsInvalidEmail(String email) throws Exception {
        assertRejected(student("John", 20, email), 400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"existing@example.com", "EXISTING@Example.COM"})
    @DisplayName("RULE-004: Reject duplicate email, ignoring case")
    void rejectsDuplicateEmail(String email) throws Exception {
        assertRejected(student("Jane", 25, email), 409);
    }

    @Test
    @DisplayName("RULE-005: Generate a unique ID automatically")
    void generatesUniqueIds() throws Exception {
        long first = createValid("a@example.com");
        Map<String, Object> body = student("Jane", 25, "b@example.com");
        body.put("id", first);
        String json = create(body).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        assertNotEquals(first, mapper.readTree(json).get("id").asLong());
    }

    @Test
    @DisplayName("RULE-006: GET of a missing ID returns 404")
    void getMissingReturns404() throws Exception {
        mockMvc.perform(get("/students/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RULE-006: DELETE of a missing ID returns 404")
    void deleteMissingReturns404() throws Exception {
        mockMvc.perform(delete("/students/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RULE-007: Rejected DELETE does not change existing records")
    void rejectedDeleteChangesNothing() throws Exception {
        createValid("a@example.com");
        String before = storage();
        mockMvc.perform(delete("/students/{id}", 999999)).andExpect(status().isNotFound());
        assertEquals(before, storage());
    }

    @Test
    @DisplayName("RULE-007: Rejected POST does not change existing records")
    void rejectedPostChangesNothing() throws Exception {
        assertRejected(student("Jo", 17, "bad"), 400);
    }

    @Test
    @DisplayName("RULE-005: Retrieve all and by generated ID with 200")
    void retrievesStudents() throws Exception {
        long id = createValid("a@example.com");
        mockMvc.perform(get("/students")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/students/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.age").value(20))
                .andExpect(jsonPath("$.email").value("a@example.com"));
    }

    @Test
    @DisplayName("RULE-006: Delete an existing student with 204, then GET returns 404")
    void deletesStudent() throws Exception {
        long id = createValid("a@example.com");
        mockMvc.perform(delete("/students/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/students/{id}", id)).andExpect(status().isNotFound());
    }
}