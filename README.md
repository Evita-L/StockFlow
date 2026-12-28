# MyStockflow

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/downloads/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue.svg)](https://www.postgresql.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-red.svg)](https://maven.apache.org/)

MyStockflow is a Java Spring Boot backend portfolio project for managing product inventory. It provides REST APIs for product CRUD operations and supports database-level search, filtering, pagination, and sorting.

The project focuses on the core problems of a basic inventory system: maintaining product records, preventing invalid stock information, finding products efficiently, and reporting stock availability through a structured API.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Architecture](#project-architecture)
- [API Documentation](#api-documentation)
- [Database Configuration](#database-configuration)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Example API Requests](#example-api-requests)
- [Future Improvements](#future-improvements)
- [Author and Project Purpose](#author-and-project-purpose)

## Features

### Implemented

- Create, retrieve, update, and delete products.
- Search products by name using a case-insensitive partial match.
- Filter products by minimum price, maximum price, or a combined price range.
- Filter products by stock availability:
  - `inStock=true` returns products with stock greater than zero.
  - `inStock=false` returns products with exactly zero stock.
- Combine multiple search and filter parameters.
- Paginate query results with configurable page size.
- Sort query results by supported entity fields in ascending or descending order.
- Validate product name, price, stock quantity, pagination values, sort field, and sort direction.
- Return HTTP `404` for missing products and HTTP `400` for invalid request data.
- Return paginated DTO responses instead of exposing Spring's `Page` implementation directly.
- Unit-test services and controllers with JUnit 5 and Mockito.
- Test specifications and database queries with an H2 in-memory database.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application language |
| Spring Boot 4.2.0 | Application framework |
| Spring Web MVC | REST API implementation |
| Spring Data JPA | Repository abstraction and database access |
| Hibernate | JPA persistence implementation |
| PostgreSQL | Runtime database |
| Maven | Dependency management and build automation |
| Lombok | Entity getters, setters, and constructors |
| JPA Specifications | Composable dynamic database queries |
| JUnit 5 | Test framework |
| Mockito | Service and repository mocking |
| H2 | In-memory database for specification integration tests |
| Spring Boot Test dependencies | MVC and JPA test support |

## Project Architecture

The project follows a conventional layered Spring Boot architecture:

```text
HTTP Request
    |
    v
Controller  -> HTTP concerns and request parameters
    |
    v
Service     -> validation, specifications, pagination, mapping
    |
    v
Repository  -> JPA persistence and dynamic specifications
    |
    v
Database
```

### Layer responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Exposes REST endpoints and delegates work to the service. |
| Service | Applies business validation, builds JPA specifications, creates pageable requests, and maps entities to DTOs. |
| Repository | Performs persistence operations through `JpaRepository` and `JpaSpecificationExecutor`. |
| Entity | Represents the `products` database table through `ProductEntity`. |
| DTO | Defines search result and paginated response structures. |
| Mapper | There is no separate mapper class or MapStruct dependency. `ProductResponseDto.fromEntity(...)` provides the current entity-to-DTO conversion. |
| Specification | Builds individual dynamic filters for name, price range, and stock availability. |
| Exception handling | Converts missing products and invalid input into structured HTTP error responses. |

### Project structure

```text
MyStockflow/
├── src/
│   ├── main/
│   │   ├── java/com/stockflow/Mystockflow/
│   │   │   ├── MystockflowApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java
│   │   │   ├── dto/
│   │   │   │   ├── ProductPageResponseDto.java
│   │   │   │   └── ProductResponseDto.java
│   │   │   ├── entity/
│   │   │   │   └── ProductEntity.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ProductNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java
│   │   │   ├── service/
│   │   │   │   └── ProductService.java
│   │   │   └── specification/
│   │   │       └── ProductSpecification.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/stockflow/Mystockflow/
│           ├── MystockflowApplicationTests.java
│           ├── controller/
│           │   └── ProductControllerTest.java
│           ├── repository/
│           │   └── ProductSpecificationIntegrationTest.java
│           └── service/
│               └── ProductServiceTest.java
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## API Documentation

Base URL:

```text
http://localhost:8080/api/products
```

### Product endpoints

| Method | Endpoint | Purpose | Status |
|---|---|---|---|
| `POST` | `/api/products` | Create a product | `201 Created` |
| `GET` | `/api/products` | Search, filter, and paginate products | `200 OK` |
| `GET` | `/api/products/{id}` | Retrieve a product by ID | `200 OK` |
| `PUT` | `/api/products/{id}` | Update an existing product | `200 OK` |
| `DELETE` | `/api/products/{id}` | Delete an existing product | `204 No Content` |

### Search query parameters

| Parameter | Type | Default | Description |
|---|---|---|---|
| `name` | String | none | Case-insensitive partial name match. |
| `minPrice` | Decimal | none | Minimum product price, inclusive. |
| `maxPrice` | Decimal | none | Maximum product price, inclusive. |
| `inStock` | Boolean | none | `true` for stock greater than zero; `false` for zero stock. |
| `page` | Integer | `0` | Zero-based page number. Must not be negative. |
| `size` | Integer | `10` | Page size. Must be greater than zero and no greater than `100`. |
| `sortBy` | String | `id` | Allowed fields: `id`, `name`, `description`, `price`, `stockQuantity`, `createdAt`. |
| `direction` | String | `asc` | Sorting direction: `asc` or `desc`. |

### Create a product

Request:

```http
POST /api/products
Content-Type: application/json
```

```json
{
  "name": "Laptop",
  "description": "Business laptop",
  "price": 1299.99,
  "stockQuantity": 25
}
```

Response: `201 Created`

```json
{
  "id": 1,
  "name": "Laptop",
  "description": "Business laptop",
  "price": 1299.99,
  "stockQuantity": 25,
  "createdAt": "2026-12-28T12:00:00"
}
```

### Get a product

```http
GET /api/products/1
```

Response: `200 OK`

```json
{
  "id": 1,
  "name": "Laptop",
  "description": "Business laptop",
  "price": 1299.99,
  "stockQuantity": 25,
  "createdAt": "2026-12-28T12:00:00"
}
```

### Update a product

```http
PUT /api/products/1
Content-Type: application/json
```

```json
{
  "name": "Updated Laptop",
  "description": "Updated description",
  "price": 1199.99,
  "stockQuantity": 20
}
```

Response: `200 OK`

```json
{
  "id": 1,
  "name": "Updated Laptop",
  "description": "Updated description",
  "price": 1199.99,
  "stockQuantity": 20,
  "createdAt": "2026-12-28T12:00:00"
}
```

The update preserves the existing product ID and creation timestamp.

### Delete a product

```http
DELETE /api/products/1
```

Response: `204 No Content` with an empty response body.

### Search and filter products

```http
GET /api/products?name=lap&minPrice=500&maxPrice=1500&inStock=true&page=0&size=10&sortBy=price&direction=desc
```

Response: `200 OK`

```json
{
  "content": [
    {
      "id": 1,
      "name": "Laptop",
      "description": "Business laptop",
      "price": 1299.99,
      "stockQuantity": 25,
      "createdAt": "2026-12-28T12:00:00"
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

### Error responses

Missing product: `404 Not Found`

```json
{
  "timestamp": "2026-12-28T12:05:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 99"
}
```

Invalid product data or search parameter: `400 Bad Request`

```json
{
  "timestamp": "2026-12-28T12:06:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Product name must not be null or blank"
}
```

## Database Configuration

The application uses PostgreSQL at runtime. `application.properties` reads database values from environment variables and does not contain hardcoded credentials:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=8080
```

Required variables:

| Variable | Example purpose |
|---|---|
| `DB_URL` | JDBC PostgreSQL URL, for example `jdbc:postgresql://localhost:5432/stockflow_db` |
| `DB_USERNAME` | PostgreSQL application username |
| `DB_PASSWORD` | PostgreSQL application password |

### Create a PostgreSQL database

The exact database and role names should be chosen locally and kept out of source control. A typical setup is:

```sql
CREATE DATABASE stockflow_db;
CREATE USER <db-user> WITH PASSWORD '<db-password>';
GRANT ALL PRIVILEGES ON DATABASE stockflow_db TO <db-user>;
```

Hibernate `ddl-auto=update` updates the application schema from entities during startup.

## Getting Started

### Prerequisites

- JDK 21
- Maven 3.9 or newer, or use the included Maven wrapper
- PostgreSQL 17 or a compatible PostgreSQL version
- Docker, optionally, for the database

### Clone the repository

```bash
git clone <gitlab-repository-url>
cd MyStockflow
```

The Maven project is located in the repository folder that contains `pom.xml`.

### Configure environment variables

PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/stockflow_db"
$env:DB_USERNAME="<db-user>"
$env:DB_PASSWORD="<db-password>"
```

Linux/macOS:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/stockflow_db"
export DB_USERNAME="<db-user>"
export DB_PASSWORD="<db-password>"
```

### Start PostgreSQL with Docker

Replace the placeholder values before running:

```bash
docker run --name mystockflow-postgres \
  -e POSTGRES_DB=stockflow_db \
  -e POSTGRES_USER=<db-user> \
  -e POSTGRES_PASSWORD=<db-password> \
  -p 5432:5432 \
  -d postgres:17
```

PowerShell:

```powershell
docker run --name mystockflow-postgres `
  -e POSTGRES_DB=stockflow_db `
  -e POSTGRES_USER=<db-user> `
  -e POSTGRES_PASSWORD=<db-password> `
  -p 5432:5432 `
  -d postgres:17
```

### Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The API is available at:

```text
http://localhost:8080/api/products
```

## Running Tests

Run the complete test suite with Maven:

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

The testing approach includes:

- JUnit 5 service unit tests with mocked `ProductRepository` dependencies.
- Mockito MockMvc controller tests that do not require PostgreSQL.
- `@DataJpaTest` specification integration tests that use H2 and execute real JPA queries.
- Spring context loading verification.

Verified test result: **38 tests executed, 0 failures, 0 errors**.

## Example API Requests

Create:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","description":"Business laptop","price":1299.99,"stockQuantity":25}'
```

Get all:

```bash
curl "http://localhost:8080/api/products"
```

Get by ID:

```bash
curl "http://localhost:8080/api/products/1"
```

Search by name:

```bash
curl "http://localhost:8080/api/products?name=lap"
```

Filter by price range and stock:

```bash
curl "http://localhost:8080/api/products?minPrice=500&maxPrice=1500&inStock=true"
```

Get available products sorted by descending price:

```bash
curl "http://localhost:8080/api/products?inStock=true&sortBy=price&direction=desc&page=0&size=10"
```

Update:

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated Laptop","description":"Updated description","price":1199.99,"stockQuantity":20}'
```

Delete:

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

## Future Improvements

The following items are planned and are **not implemented** in the current project:

- Stock movement history and audit records.
- Product categories and category filtering.
- Supplier management.
- Purchase and sales order management.
- Authentication and role-based authorization.
- API documentation through OpenAPI/Swagger.
- Container orchestration and production deployment configuration.
- Database migrations through a dedicated migration tool.
- Integration with an external inventory or warehouse system.

## Author and Project Purpose

MyStockflow is a portfolio and learning project demonstrating backend development with Java and Spring Boot. It covers REST API design, layered architecture, JPA persistence, dynamic specifications, database pagination and sorting, DTO mapping, validation, exception handling, and automated testing.

