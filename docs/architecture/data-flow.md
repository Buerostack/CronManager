# Data Flow Architecture

## Job Loading Flow

This diagram shows how jobs are loaded from YAML files into the Quartz scheduler at application startup.

```mermaid
sequenceDiagram
    participant App as Application
    participant JRS as JobReaderService
    participant FS as File System
    participant CS as CronService
    participant QS as Quartz Scheduler

    App->>JRS: Initialize
    JRS->>FS: Read DSL directory
    FS-->>JRS: List of YAML files
    loop For each YAML file
        JRS->>FS: Read file content
        FS-->>JRS: YAML content
        JRS->>JRS: Parse YAML to YamlJob objects
    end
    JRS->>CS: Load jobs
    loop For each job
        CS->>QS: Schedule job with cron trigger
        QS-->>CS: Job scheduled
    end
    CS-->>App: All jobs loaded
```

## HTTP Job Execution Flow

This diagram illustrates the execution flow for HTTP request jobs.

```mermaid
sequenceDiagram
    participant QS as Quartz Scheduler
    participant HJ as HttpRequestJob
    participant HH as HttpHelper
    participant API as External API
    participant HS as HistoryService
    participant DB as Database

    QS->>HJ: Trigger job execution (cron)
    HJ->>HH: Execute HTTP request
    Note over HJ,HH: Job parameters:<br/>URL, method, body, headers
    HH->>API: Send HTTP request
    API-->>HH: HTTP response
    HH->>HH: Log request/response
    HH-->>HJ: Return result
    HJ->>HS: Record execution
    HS->>DB: Save execution history
    DB-->>HS: Confirmed
    HJ-->>QS: Execution complete
```

## Shell Job Execution Flow

This diagram shows the execution flow for shell script jobs.

```mermaid
sequenceDiagram
    participant QS as Quartz Scheduler
    participant SJ as ShellExecuteJob
    participant SEH as ShellExecutionHelper
    participant OS as Operating System
    participant HS as HistoryService
    participant DB as Database

    QS->>SJ: Trigger job execution (cron)
    SJ->>SEH: Execute shell command
    Note over SJ,SEH: Job parameters:<br/>command, allowedEnvs
    SEH->>SEH: Build environment variables
    Note over SEH: Filter to allowed vars only
    SEH->>OS: Execute command with env
    OS-->>SEH: Process output + exit code
    SEH->>SEH: Log output
    SEH-->>SJ: Return result
    SJ->>HS: Record execution
    HS->>DB: Save execution history
    DB-->>HS: Confirmed
    SJ-->>QS: Execution complete
```

## Manual Job Trigger Flow

This diagram shows the flow when a job is manually triggered via the REST API.

```mermaid
sequenceDiagram
    participant Client as API Client
    participant CC as CronController
    participant CS as CronService
    participant QS as Quartz Scheduler
    participant Job as Job Instance
    participant HS as HistoryService

    Client->>CC: POST /execute/{file}/{job}
    CC->>CS: executeJob(file, job)
    CS->>QS: triggerJob(jobKey)
    QS->>Job: execute()
    Job->>Job: Run job logic
    Job->>HS: Record execution
    Job-->>QS: Complete
    QS-->>CS: Job triggered
    CS-->>CC: Execution started
    CC-->>Client: 200 OK
```

## Job Stop Flow

This diagram illustrates how running jobs are stopped.

```mermaid
sequenceDiagram
    participant Client as API Client
    participant CC as CronController
    participant CS as CronService
    participant QS as Quartz Scheduler
    participant Job as Running Job

    Client->>CC: POST /stop/{file}/{job}
    CC->>CS: stopJob(file, job)
    CS->>QS: interrupt(jobKey)
    QS->>Job: interrupt()
    Job->>Job: Check interrupt flag
    Job->>Job: Cleanup and exit
    Job-->>QS: Interrupted
    QS-->>CS: Job stopped
    CS-->>CC: Success
    CC-->>Client: 200 OK
```

## Job Listing Flow

This diagram shows how job information is retrieved.

```mermaid
sequenceDiagram
    participant Client as API Client
    participant CC as CronController
    participant CS as CronService
    participant QS as Quartz Scheduler

    Client->>CC: GET /jobs
    CC->>CS: getAllJobs()
    CS->>QS: getJobKeys()
    QS-->>CS: List of JobKeys
    loop For each job
        CS->>QS: getJobDetail(key)
        QS-->>CS: JobDetail
        CS->>QS: getTrigger(key)
        QS-->>CS: Trigger info
        CS->>CS: Build job info map
    end
    CS-->>CC: Complete job list
    CC-->>Client: JSON response
```

## Configuration Data Flow

```mermaid
graph LR
    A[YAML Files] -->|Read| B[JobReaderService]
    B -->|Parse| C[YamlJob Objects]
    C -->|Convert| D[Quartz JobDetail]
    C -->|Convert| E[Quartz Trigger]
    D --> F[Quartz Scheduler]
    E --> F
    F -->|Execute| G[Job Instance]
    G -->|Use| H[ApplicationProperties]
    H -->|Environment Vars| I[Shell Scripts]
    H -->|Base Path| J[HTTP URLs]

    style A fill:#e1f5ff
    style F fill:#fff4e1
    style H fill:#ffe1e1
```

## Error Handling Flow

```mermaid
graph TD
    A[Job Execution] -->|Success| B[Log Success]
    A -->|Exception| C[Catch Exception]
    B --> D[Record in History]
    C --> E[Log Error Details]
    E --> F[Record Failure in History]
    F --> G{Retry Policy?}
    G -->|Yes| H[Schedule Retry]
    G -->|No| I[Mark as Failed]
    H --> A
    I --> D

    style A fill:#e1f5ff
    style B fill:#d4edda
    style C fill:#f8d7da
    style D fill:#fff4e1
```

## Key Data Flows

### 1. Job Definition to Execution
1. YAML files stored in `DSL/samples/`
2. JobReaderService reads and parses YAML on startup
3. CronService schedules jobs with Quartz
4. Quartz triggers jobs based on cron expressions
5. Job instances execute their logic
6. Results recorded in database

### 2. Environment Variable Flow
1. Variables defined in `application.yml` under `shellEnvironment`
2. Job definition specifies `allowedEnvs` list
3. ShellExecutionHelper filters environment to allowed variables only
4. Filtered environment passed to shell process
5. Script executes with restricted environment

### 3. Execution History Flow
1. Job begins execution
2. Start time and status recorded
3. Job completes (success or failure)
4. End time and result recorded
5. History persisted to database
6. Available via REST API

### 4. HTTP Request Flow
1. Job triggered by Quartz
2. HttpHelper prepares request (URL, method, headers, body)
3. HTTP client executes request
4. Response captured and logged
5. Status code evaluated for success/failure
6. Result returned to job

### 5. Shell Script Flow
1. Job triggered by Quartz
2. ShellExecutionHelper prepares environment
3. ProcessBuilder creates process with filtered environment
4. Process executes script
5. Output streams captured (stdout/stderr)
6. Exit code evaluated
7. Result returned to job

## Performance Considerations

- **Lazy Loading**: Jobs loaded once at startup, not on each execution
- **Thread Pooling**: Quartz manages thread pool for concurrent job execution
- **Async Execution**: Jobs run asynchronously, API calls return immediately
- **Database Connection Pooling**: HikariCP manages database connections efficiently
- **Streaming Output**: Large script outputs handled with stream processing
