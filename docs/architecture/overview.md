# CronManager Architecture Overview

## System Overview

CronManager is a Spring Boot application that provides scheduled job execution capabilities through a RESTful API. It uses Quartz Scheduler as the underlying scheduling engine and supports two types of jobs:

1. **HTTP Request Jobs** - Execute HTTP requests (GET, POST, PUT, DELETE, PATCH)
2. **Shell Execution Jobs** - Run shell scripts with environment variable support

## High-Level Architecture

```mermaid
graph TB
    A[Client/User] -->|REST API| B[CronController]
    B --> C[CronService]
    C --> D[Quartz Scheduler]
    C --> E[JobReaderService]
    E -->|Reads YAML| F[DSL Files]
    D -->|Triggers| G[HttpRequestJob]
    D -->|Triggers| H[ShellExecuteJob]
    G -->|Executes| I[HttpHelper]
    H -->|Executes| J[ShellExecutionHelper]
    I -->|HTTP Calls| K[External APIs]
    J -->|Shell Commands| L[Scripts/Commands]
    C --> M[JobExecutionHistoryService]
    M --> N[(Database)]

    style A fill:#e1f5ff
    style D fill:#fff4e1
    style N fill:#ffe1e1
```

## Component Responsibilities

### Presentation Layer

**CronController** (`ee.buerostack.cronmanager.controllers`)
- Exposes REST endpoints for job management
- Handles manual job execution requests
- Provides job status and listing endpoints
- Returns job execution history

### Business Logic Layer

**CronService** (`ee.buerostack.cronmanager.services`)
- Core service managing job lifecycle
- Interacts with Quartz Scheduler
- Coordinates job execution and stopping
- Manages job execution history

**JobReaderService** (`ee.buerostack.cronmanager.services`)
- Reads and parses YAML job definitions
- Validates job configurations
- Converts YAML to job objects

**JobExecutionHistoryService** (`ee.buerostack.cronmanager.services`)
- Records job execution events
- Provides execution history retrieval
- Manages database persistence

### Execution Layer

**HttpHelper** (`ee.buerostack.cronmanager.services`)
- Executes HTTP requests
- Handles different HTTP methods
- Manages request/response logging
- Provides error handling

**ShellExecutionHelper** (`ee.buerostack.cronmanager.services`)
- Executes shell commands and scripts
- Manages environment variable injection
- Handles process execution and output capture
- Provides security through environment whitelisting

### Data Layer

**JobExecutionHistoryRepository** (`ee.buerostack.cronmanager.repository`)
- JPA repository for execution history
- Provides query methods for history retrieval

**Database**
- PostgreSQL for production (Docker)
- H2 for development/testing
- Liquibase for schema management

### Domain Models

**YamlJob** (`ee.buerostack.cronmanager.model`)
- Represents job definitions from YAML files
- Contains trigger (cron expression)
- Specifies job type (http/exec)

**HttpRequestJob** (`ee.buerostack.cronmanager.model`)
- Quartz job implementation for HTTP requests
- Implements job execution logic
- Handles HTTP-specific parameters

**ShellExecuteJob** (`ee.buerostack.cronmanager.model`)
- Quartz job implementation for shell execution
- Implements job execution logic
- Handles shell-specific parameters

**JobExecutionHistory** (`ee.buerostack.cronmanager.model`)
- Entity representing job execution records
- Tracks execution status, timestamps, and results

## Technology Stack

- **Framework**: Spring Boot 3.x
- **Scheduler**: Quartz Scheduler
- **Database**: PostgreSQL (production), H2 (development)
- **Schema Migration**: Liquibase
- **Build Tool**: Gradle
- **Runtime**: Java 17+
- **Containerization**: Docker + Docker Compose

## Key Design Decisions

### 1. YAML Configuration
Jobs are defined in YAML files rather than database or code to:
- Enable version control of job definitions
- Allow easy job modification without redeployment
- Support declarative job configuration
- Facilitate job sharing across environments

### 2. Quartz Scheduler
Chosen for:
- Enterprise-grade scheduling capabilities
- Robust cron expression support
- Built-in clustering support (future)
- Spring Boot integration

### 3. Dual Job Types
HTTP and Shell jobs cover the majority of automation use cases:
- HTTP jobs for API orchestration
- Shell jobs for system tasks and custom logic

### 4. Environment Variable Whitelisting
Shell jobs use explicit environment variable whitelisting for security:
- Prevents accidental exposure of sensitive data
- Explicit configuration of allowed variables
- Controlled access to system environment

### 5. RESTful Management
REST API enables:
- Manual job triggering
- Job status monitoring
- Integration with external systems
- Dynamic job management

## Security Considerations

1. **Non-root Container User**: Application runs as dedicated `cronmanager` user
2. **Environment Isolation**: Only whitelisted environment variables passed to shell scripts
3. **Script Validation**: Scripts must be explicitly configured in job definitions
4. **CORS Configuration**: Configurable allowed origins for API access
5. **No Dynamic Code Execution**: All jobs predefined in configuration files

## Scalability Considerations

- **Stateless Design**: Application can be scaled horizontally
- **Database Persistence**: Job execution history stored in PostgreSQL
- **Future Clustering**: Quartz supports clustering for high availability
- **Resource Management**: Jobs execute in separate threads managed by Quartz

## Monitoring and Observability

- **Spring Actuator**: Health checks and metrics endpoints
- **Execution History**: Database-backed execution tracking
- **Logging**: Structured logging with SLF4J/Logback
- **Job Status API**: Real-time job status through REST endpoints
