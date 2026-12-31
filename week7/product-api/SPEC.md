**Product Management API – Software Specification**

**1. Project Overview**

Develop a RESTful Product Management API using Spring Boot.

The application should allow users to create, retrieve, update, and
delete products.

**2. Technology Stack**

- Java 17

- Spring Boot 3.x

- Spring Data JPA

- H2 Database

- Maven

- JUnit 5

- Mockito

- Spring Boot Test

- MockMvc

**3. Product Entity**

Each product must contain the following fields:

| **Field**   | **Data Type** | **Description**           |
|-------------|---------------|---------------------------|
| id          | Long          | Unique product identifier |
| name        | String        | Product name              |
| description | String        | Product description       |
| price       | Double        | Product price             |
| quantity    | Integer       | Available stock           |
| category    | String        | Product category          |

The ID must be automatically generated.

**4. REST API Endpoints**

| **HTTP Method** | **Endpoint**       | **Description**          |
|-----------------|--------------------|--------------------------|
| POST            | /api/products      | Create a product         |
| GET             | /api/products      | Retrieve all products    |
| GET             | /api/products/{id} | Retrieve a product by ID |
| PUT             | /api/products/{id} | Update a product         |
| DELETE          | /api/products/{id} | Delete a product         |

**5. Business Rules and Validation**

**RULE-001: Product Name**

- Product name is mandatory.

- Minimum length: 3 characters.

- Maximum length: 50 characters.

- Leading and trailing whitespace must not count toward the length.

- Invalid product names must be rejected.

**RULE-002: Product Price**

- Product price must be greater than zero.

- Maximum allowed price is 100000.

- Both boundary values must be accepted: price must be greater than 0
  and less than or equal to 100000.

- Zero, negative values, and values above 100000 must be rejected.

**RULE-003: Product Quantity**

- Minimum quantity is 0.

- Maximum quantity is 1000.

- Both boundary values must be accepted.

- Negative quantities and quantities above 1000 must be rejected.

**RULE-004: Product Category**

- Category is mandatory.

- Allowed categories:

  - ELECTRONICS

  - BOOKS

  - CLOTHING

  - GROCERY

- Other categories must be rejected.

**RULE-005: Duplicate Product**

- Products with the same name and category must not be created more than
  once.

- Product name comparison must be case-insensitive.

- Duplicate product creation must return HTTP 409 Conflict.

**RULE-006: Retrieve Product**

- Retrieving an existing product must return HTTP 200 OK.

- Retrieving a non-existing product must return HTTP 404 Not Found.

**RULE-007: Update Product**

- An existing product can be updated.

- Updating a non-existing product must return HTTP 404 Not Found.

- An update must satisfy all product validation rules.

- An invalid update must not modify the existing product.

**RULE-008: Delete Product**

- An existing product can be deleted.

- Successful deletion must return HTTP 204 No Content.

- Deleting a non-existing product must return HTTP 404 Not Found.

**RULE-009: Data Integrity**

- Any rejected create or update request must leave the database
  unchanged.

- Failed operations must not partially modify product data.

- Product IDs must remain unchanged during updates.

**RULE-010: Product Listing**

- GET /api/products must return all existing products.

- If no products exist, return HTTP 200 with an empty JSON array.

**6. HTTP Response Requirements**

| **Scenario**       | **Expected HTTP Status** |
|--------------------|--------------------------|
| Product created    | 201 Created              |
| Products retrieved | 200 OK                   |
| Product retrieved  | 200 OK                   |
| Product updated    | 200 OK                   |
| Product deleted    | 204 No Content           |
| Invalid input      | 400 Bad Request          |
| Product not found  | 404 Not Found            |
| Duplicate product  | 409 Conflict             |

**7. Integration Testing Requirements**

Write integration tests using JUnit 5 and Spring Boot Test.

Requirements:

1.  Cover every business rule from RULE-001 through RULE-010 at least
    once.

2.  Include the corresponding rule ID in every test's display name.

3.  Derive expected results exclusively from this specification.

4.  Do not use implementation behavior as the source of expected values.

5.  Read source code only to identify class names, endpoint mappings,
    and JSON field names.

6.  Test all validation boundaries, including values immediately below
    and above the allowed limits.

7.  Test both successful and rejected requests.

8.  For every rejected create or update request, verify that the
    database remains unchanged.

9.  Verify HTTP response status codes and relevant response fields.

10. Use a real Spring application context and an integration-test
    database.

11. Clean up test data between test cases.

12. Do not modify production code merely to make a failing test pass.

**8. Test Execution**

Run the complete integration test suite using:

mvn clean test

After execution:

- Report the total number of tests.

- Report passed and failed tests.

- Identify the corresponding business rule for each failure.

- If a test fails, determine whether the implementation or the test
  contradicts this specification.

- Do not weaken or change assertions just to make tests pass.

**9. Acceptance Criteria**

The implementation is considered compliant only when:

- All ten business rules are satisfied.

- All specified API endpoints work correctly.

- All validation boundaries are tested.

- Rejected requests do not modify existing database records.

- All integration tests pass.
