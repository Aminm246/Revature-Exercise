**AGENTS.md – Project Development Instructions**

**1. General Instructions**

- Follow the requirements documented in SPEC.md.

- Treat SPEC.md as the authoritative source for business rules and
  expected application behavior.

- Read SPEC.md completely before implementing features or writing tests.

- Do not assume requirements that are not documented in SPEC.md.

- If requirements are unclear or contradictory, ask for clarification
  instead of making assumptions.

- Follow the existing project architecture and coding conventions.

**2. Technology Stack**

Use the following technologies:

- Java 17

- Spring Boot 3.x

- Spring Web

- Spring Data JPA

- Hibernate ORM

- H2 Database for testing

- Maven

- JUnit 5

- Mockito

- Spring Boot Test

- MockMvc

Do not introduce additional dependencies unless necessary.

**3. Project Architecture**

Follow a layered architecture:

src/main/java/com/example/product/

controller/

ProductController.java

service/

ProductService.java

repository/

ProductRepository.java

entity/

Product.java

dto/

ProductRequest.java

ProductResponse.java

exception/

GlobalExceptionHandler.java

Responsibilities:

- Controller: Handle HTTP requests and responses.

- Service: Implement business logic and validations.

- Repository: Handle database operations.

- Entity: Define database entities.

- DTO: Handle request and response data.

- Exception: Handle application exceptions consistently.

**4. Coding Standards**

- Follow Java naming conventions.

- Use meaningful class, method, and variable names.

- Keep methods small and focused.

- Avoid duplicate code.

- Use constructor-based dependency injection.

- Avoid field injection using @Autowired.

- Use appropriate access modifiers.

- Add meaningful exception handling.

- Avoid unnecessary comments.

- Do not introduce unnecessary design patterns.

- Do not modify unrelated classes or files.

**5. Business Rules**

- Implement all business rules defined in SPEC.md.

- Do not introduce additional business rules.

- Do not change specified validation limits.

- Do not change expected HTTP status codes.

- Do not silently ignore invalid requests.

- Ensure rejected requests do not modify database records.

- Maintain data consistency during create and update operations.

**6. Integration Testing Guidelines**

Use JUnit 5 and Spring Boot Test.

Testing requirements:

- Use @SpringBootTest to load the actual application context.

- Use @AutoConfigureMockMvc for REST API integration tests.

- Use MockMvc to invoke REST endpoints.

- Use an H2 database for integration testing.

- Use @Transactional where appropriate, but do not rely on rollback
  alone to verify rejected requests leave the database unchanged.

- Verify database state before and after rejected requests.

- Do not mock the controller, service, or repository in full-stack
  integration tests.

- Test successful and unsuccessful scenarios.

- Test minimum and maximum boundary values.

- Test values immediately outside the specified boundaries.

- Test missing, null, empty, and invalid input wherever specified.

- Verify HTTP status codes and response content.

- Clean up test data to maintain test independence.

**Test Naming**

- Use descriptive test method names.

- Use JUnit 5 @DisplayName.

- Include the exact rule ID from SPEC.md in every relevant test display
  name.

Example:

@Test

@DisplayName("RULE-001: Reject product name shorter than 3 characters")

void shouldRejectShortProductName() {

// Test implementation

}

**7. Specification Compliance**

- Derive all test expectations from SPEC.md.

- Never derive expected results from the current implementation.

- Read production source code only for class names, endpoint mappings,
  and JSON field names when generating specification-based tests.

- Do not change test assertions to accommodate incorrect implementation
  behavior.

- Do not modify SPEC.md to make failing tests pass.

- If implementation behavior contradicts SPEC.md, report the
  discrepancy.

- Cover every rule ID at least once.

- For every rejected request, assert that no unintended database changes
  occurred.

**8. Handling Test Failures**

When a test fails:

1.  Identify the failing test and its associated rule ID.

2.  Review the relevant requirement in SPEC.md.

3.  Identify the actual application behavior.

4.  Compare actual behavior against the specified expected behavior.

5.  Classify the failure as:

    - Implementation defect

    - Test defect

    - Specification ambiguity or contradiction

6.  Explain the reason for the failure.

7.  Do not modify assertions merely to achieve a passing test.

8.  Do not modify production code unless explicitly requested.

**9. Build and Test Commands**

Use Maven.

Compile the application:

mvn clean compile

Run all tests:

mvn clean test

Run a specific test class:

mvn -Dtest=ProductIntegrationTest test

**10. Final Reporting**

After completing the task, provide:

- Summary of changes.

- List of files created or modified.

- Number of tests executed.

- Number of passed tests.

- Number of failed tests.

- Business rule IDs covered.

- Details of failures and their root causes.

- Any implementation violations against SPEC.md.

**11. Important Restrictions**

- Do not modify production code when the task is limited to writing
  tests.

- Do not delete existing tests.

- Do not weaken assertions.

- Do not skip failing tests.

- Do not invent expected values.

- Do not introduce unnecessary dependencies.

- Do not claim tests passed without actually executing them.

- Always prioritize correctness and specification compliance over making
  tests pass.
