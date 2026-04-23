# PROJECT_CONTEXT.md

## 1. Overview

- **Name:** `dq-dashboard-backend`
This project is part of the broader **Data Quality Dashboard** initiative. 

**Purpose:** It delivers the backend of the application and is responsible for:

- Providing a robust and extensible model for representing data quality (DQ) metrics
- Exposing an API through which the frontend can execute data quality rules and retrieve results
- Integrating with an OLAP repository that stores the data required to compute those metrics

The system enables the evaluation, monitoring, and visualization of data quality across datasets.

- **Target users:** Data quality consultants, ETL engineers, data modelers, BI consultants.
- **Business goal:** Define, execute, and monitor data quality metrics on structured healthcare data.
---

## 2. Objectives

The main objectives of this backend are:

- Standardize the definition and execution of data quality rules
- Enable scalable computation of DQ metrics over large datasets (OLAP)
- Provide a clear and consistent API for frontend interaction
- Support extensibility for new metrics, rules, and data sources
- Ensure performance suitable for analytical workloads (near real-time or batch)

---

## 3. Core Responsibilities

### 3.1 Data Quality Model
- Define a flexible schema for:
  - Metrics (e.g., completeness, consistency, validity)
  - Rules (logical checks applied to data)
  - Results (outputs of rule execution)
- Support parametrization of rules
- Allow reuse of metric definitions across datasets

### 3.2 Rule Execution Engine
- Accept rule execution requests from the API
- Translate rules into queries executable in the OLAP engine
- Trigger computation and return results
- Support:
  - On-demand execution
  - (Optional) scheduled execution
- Store the result of metrics computations to avoid repeating it.

### 3.3 API Layer
- Expose endpoints for:
  - Managing DQ rules and metrics
  - Executing rules
  - Retrieving results
- Follow REST principles (unless otherwise specified)
- Return consistent, structured responses

### 3.4 OLAP Integration
- Connect to the OLAP repository (e.g., ClickHouse, StarRocks, Pinot, etc.)
- Generate optimized queries for analytical workloads
- Handle large-scale data efficiently
- Avoid moving large datasets outside the OLAP engine

---

## 4. Architecture (High-Level)
Frontend (Dashboard UI)
↓
Backend API (this project)
↓
Rule Engine / Query Generator
↓
OLAP Repository (analytical data storage)

## Request flow##
1. Front-end (not in scope of this project) asks request REST API of this backend to create a new data quality metric, execute a predefined metric or retrieve the result of a metric that was executed. 
2. API layer endpoint validated inputs --> maps to the corresponding controller to: a) create metric, b) edit metric, c) compute metric; or d) retrieve result of a computed metric.--> The controller calls the appropiate service.
3. The service translates the action into the approriate OLAP language request.
4. The request is sent to the OLAP repository.
5. The result is sent from the OLAP repository to this backend.
6. The backend reports the operation result to the frontend and any error or incidence that occurred during the procesing of the request.


---

## 5. Key Concepts

### Key principles:
- Push computation to the OLAP layer
- Minimize data transfer
- Optimize for read-heavy workloads
### Data Quality Metric
A measurable indicator of data quality (e.g., % of non-null values).

### Rule
A logical condition applied to a dataset to evaluate quality (e.g., "column X must not be null").

### Execution
The process of applying a rule to data and computing a result.

### Result
The output of a rule execution, typically including:
- Metric value
- Pass/fail status
- Execution metadata (timestamp, dataset, parameters)

---

## 6. Design Principles

- **Modularity**: Separate concerns (API, rule engine, data access)
- **Extensibility**: Easy to add new metrics and rules
- **Performance-first**: Designed for OLAP-scale queries
- **Stateless API**: Backend should not rely on in-memory session state
- **Reproducibility**: Rule executions should be deterministic

---

## 7. Non-Goals

- Not responsible for data ingestion pipelines
- Not responsible for frontend visualization
- Not a full data governance platform
- Not intended for OLTP workloads

---

## 8. AI Coding Guidelines (Critical)

When generating or modifying code, the AI must:

- Follow existing project structure and naming conventions
- Prefer clarity over cleverness
- Avoid introducing unnecessary dependencies
- Ensure all logic is compatible with OLAP-based execution
- Do not move computation outside the OLAP engine unless strictly necessary
- Generate testable, modular components
- Always consider performance implications of queries

---

## 9. Expected Tech Patterns

- Query generation instead of in-memory computation
- Use of SQL (or SQL-like) for rule execution
- Clear separation between:
  - Domain model
  - Service layer
  - Data access layer

---

## 10. Future Extensions (Optional)

- Scheduling of DQ checks
- Historical tracking of DQ metrics
- Alerting based on thresholds
- Integration with external data governance tools

---

## 11. How to Think About This Project (for AI)

This is **not** a CRUD backend.

This is:
- A **rule execution system**
- A **query generation engine**
- A **bridge between business rules and OLAP analytics**

Always prioritize:
1. Correctness of rule logic
2. Efficiency of generated queries
3. Clean API contracts

## 12. Technology Stack

### Backend

- Language: Java 25
- Framework: Spring Boot
- Build Tool: Maven
- Purpose: Expose REST APIs, orchestrate rule execution, and generate analytical queries

### API Layer

- Style: REST
- Data Format: JSON
- Documentation: OpenAPI (Swagger)
- Design Principles:
  - Stateless endpoints
  - Clear separation between request, service, and response layers
  - Consistent error handling

### OLAP Layer

- Engine: ClickHouse
- Purpose: Execute analytical queries for data quality metrics at scale
- Key Principle: 
  - ALL heavy computation must be executed in ClickHouse (not in the backend)

### Data Access Strategy

- Approach: SQL query generation (no heavy ORM usage)
- Allowed:
  - Lightweight JDBC / query builders
- Avoid:
  - Hibernate-style ORM for analytical queries
- Rationale:
  - Full control over query performance
  - Optimization for columnar execution

### Query Design Principles

- Push computation to ClickHouse:
  - Aggregations
  - Filtering
  - Joins
- Minimize:
  - Data transfer to backend
  - In-memory processing
- Prefer:
  - Pre-aggregations where applicable
  - Materialized views (if needed in OLAP layer)

### Testing

- Unit Testing:
  - JUnit 5
  - Mockito (for mocking dependencies)
- Integration Testing:
  - Spring Boot test framework
  - Tests against ClickHouse (containerized if possible)
- Focus:
  - Rule logic correctness
  - Query generation validation

### Infrastructure

- Containerization: Docker
- Runtime: JVM (Java 25)
- Deployment: Kubernetes (optional / environment-dependent)
- Configuration:
  - Externalized configuration (application.yml / environment variables)

---

## 13. Technical Constraints (Critical for AI)

- Do NOT perform large-scale data processing in memory
- Do NOT load full datasets into Java objects
- Do NOT use ORM-generated queries for analytical workloads
- ALWAYS generate explicit SQL for ClickHouse
- Queries must be optimized for:
  - Columnar storage
  - Large datasets
  - Aggregation-heavy workloads

---

## 14. Recommended Patterns

- Service Layer:
  - Orchestrates rule execution
  - Delegates query generation

- Query Builder Layer:
  - Translates rules into SQL
  - Isolated and testable

- Repository Layer:
  - Executes SQL against ClickHouse
  - Returns minimal required data

---

## 15. Anti-Patterns (Must Be Avoided)

- Fetching full tables into memory
- Business logic implemented outside SQL when it can be pushed to OLAP
- Tight coupling between API and query logic
- Overuse of generic repositories (e.g., CRUD-style for analytical data)