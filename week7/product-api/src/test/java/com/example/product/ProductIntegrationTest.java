package com.example.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.example.product.dto.ProductResponse;
import com.example.product.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private ProductRepository repository;

    // Start every test with an empty database
    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    // Builds a request body
    private static Map<String, Object> product(Object name, Object price, Object quantity, Object category) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("description", "Sample description");
        body.put("price", price);
        body.put("quantity", quantity);
        body.put("category", category);
        return body;
    }

    private static Map<String, Object> valid() {
        return product("Laptop", 500.0, 10, "ELECTRONICS");
    }

    private ResultActions create(Map<String, Object> body) throws Exception {
        return mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)));
    }

    private ResultActions update(long id, Map<String, Object> body) throws Exception {
        return mockMvc.perform(put("/api/products/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)));
    }

    private long createValid() throws Exception {
        String json = create(valid()).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("id").asLong();
    }

    private List<ProductResponse> database() {
        return repository.findAll().stream().map(ProductResponse::from).toList();
    }

    // Rejected request must leave the database unchanged
    private void assertCreateRejected(Map<String, Object> body, int expectedStatus) throws Exception {
        createValid();
        List<ProductResponse> before = database();
        create(body).andExpect(status().is(expectedStatus));
        assertEquals(before, database());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 50})
    @DisplayName("RULE-001: Accept name of 3 and 50 characters")
    void acceptsNameBoundaries(int length) throws Exception {
        create(product("a".repeat(length), 10.0, 1, "BOOKS")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "ab", "  ab  ",
            "abcdefghijabcdefghijabcdefghijabcdefghijabcdefghija"})
    @DisplayName("RULE-001: Reject missing name or trimmed length outside 3-50")
    void rejectsInvalidName(String name) throws Exception {
        assertCreateRejected(product(name, 10.0, 1, "BOOKS"), 400);
    }

    @Test
    @DisplayName("RULE-001: Outer spaces do not count toward the maximum length")
    void ignoresOuterSpaces() throws Exception {
        create(product("  " + "a".repeat(50) + "  ", 10.0, 1, "BOOKS")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.01, 100000})
    @DisplayName("RULE-002: Accept price just above 0 and exactly 100000")
    void acceptsPriceBoundaries(double price) throws Exception {
        create(product("Novel", price, 1, "BOOKS")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.price").value(price));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1, 0, 100000.01})
    @DisplayName("RULE-002: Reject negative, zero and above-maximum price")
    void rejectsInvalidPrice(double price) throws Exception {
        assertCreateRejected(product("Novel", price, 1, "BOOKS"), 400);
    }

    @Test
    @DisplayName("RULE-002: Reject missing price")
    void rejectsMissingPrice() throws Exception {
        assertCreateRejected(product("Novel", null, 1, "BOOKS"), 400);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1000})
    @DisplayName("RULE-003: Accept quantity 0 and 1000")
    void acceptsQuantityBoundaries(int quantity) throws Exception {
        create(product("Novel", 10.0, quantity, "BOOKS")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1001})
    @DisplayName("RULE-003: Reject quantity -1 and 1001")
    void rejectsInvalidQuantity(int quantity) throws Exception {
        assertCreateRejected(product("Novel", 10.0, quantity, "BOOKS"), 400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ELECTRONICS", "BOOKS", "CLOTHING", "GROCERY"})
    @DisplayName("RULE-004: Accept each allowed category")
    void acceptsAllowedCategories(String category) throws Exception {
        create(product("Item", 10.0, 1, category)).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"TOYS"})
    @DisplayName("RULE-004: Reject missing or unlisted category")
    void rejectsInvalidCategory(String category) throws Exception {
        assertCreateRejected(product("Item", 10.0, 1, category), 400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Laptop", "LAPTOP", "laptop"})
    @DisplayName("RULE-005: Duplicate name and category returns 409, ignoring case")
    void rejectsDuplicate(String name) throws Exception {
        assertCreateRejected(product(name, 20.0, 2, "ELECTRONICS"), 409);
    }

    @Test
    @DisplayName("RULE-005: Same name in another category is allowed")
    void allowsSameNameOtherCategory() throws Exception {
        createValid();
        create(product("Laptop", 500.0, 1, "BOOKS")).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("RULE-006: Existing product returns 200")
    void getsExisting() throws Exception {
        long id = createValid();
        mockMvc.perform(get("/api/products/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    @DisplayName("RULE-006: Missing product returns 404")
    void getMissing() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RULE-007: Update an existing product")
    void updatesExisting() throws Exception {
        long id = createValid();
        update(id, product("Tablet", 300.0, 5, "ELECTRONICS")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tablet"))
                .andExpect(jsonPath("$.price").value(300.0))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    @DisplayName("RULE-007: Updating a missing product returns 404")
    void updateMissing() throws Exception {
        update(999999, valid()).andExpect(status().isNotFound());
    }

    static Stream<Arguments> invalidUpdates() {
        return Stream.of(
                Arguments.of(product("ab", 10.0, 1, "BOOKS")),
                Arguments.of(product("a".repeat(51), 10.0, 1, "BOOKS")),
                Arguments.of(product("Novel", 0.0, 1, "BOOKS")),
                Arguments.of(product("Novel", 100000.01, 1, "BOOKS")),
                Arguments.of(product("Novel", 10.0, -1, "BOOKS")),
                Arguments.of(product("Novel", 10.0, 1001, "BOOKS")),
                Arguments.of(product("Novel", 10.0, 1, "TOYS")));
    }

    @ParameterizedTest
    @MethodSource("invalidUpdates")
    @DisplayName("RULE-007 and RULE-009: Invalid update returns 400 and changes nothing")
    void rejectsInvalidUpdate(Map<String, Object> body) throws Exception {
        long id = createValid();
        List<ProductResponse> before = database();
        update(id, body).andExpect(status().isBadRequest());
        assertEquals(before, database());
    }

    @Test
    @DisplayName("RULE-008: Delete an existing product with 204")
    void deletesExisting() throws Exception {
        long id = createValid();
        mockMvc.perform(delete("/api/products/{id}", id)).andExpect(status().isNoContent());
        assertEquals(List.of(), database());
    }

    @Test
    @DisplayName("RULE-008: Deleting a missing product returns 404")
    void deleteMissing() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RULE-009: Product ID stays the same during an update")
    void keepsIdOnUpdate() throws Exception {
        long id = createValid();
        Map<String, Object> body = valid();
        body.put("id", id + 100);
        update(id, body).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        assertEquals(1, repository.count());
    }

    @Test
    @DisplayName("RULE-010: Empty list returns 200 and []")
    void listsEmpty() throws Exception {
        mockMvc.perform(get("/api/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("RULE-010: List returns all products")
    void listsAll() throws Exception {
        createValid();
        create(product("Novel", 10.0, 1, "BOOKS")).andExpect(status().isCreated());
        mockMvc.perform(get("/api/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}