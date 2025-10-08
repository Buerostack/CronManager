# Project File Structure

## Directory Tree

```
CronManager/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ee/
│   │   │       └── buerostack/
│   │   │           └── cronmanager/
│   │   │               ├── CronManagerApplication.java
│   │   │               ├── configuration/
│   │   │               │   ├── ApplicationProperties.java
│   │   │               │   ├── CORSConfiguration.java
│   │   │               │   ├── JacksonConfiguration.java
│   │   │               │   └── QuartzSchedulerConfig.java
│   │   │               ├── controllers/
│   │   │               │   └── CronController.java
│   │   │               ├── domain/
│   │   │               │   └── HeartBeatInfo.java
│   │   │               ├── model/
│   │   │               │   ├── HttpRequestJob.java
│   │   │               │   ├── JobExecutionHistory.java
│   │   │               │   ├── ShellExecuteJob.java
│   │   │               │   └── YamlJob.java
│   │   │               ├── repository/
│   │   │               │   └── JobExecutionHistoryRepository.java
│   │   │               ├── services/
│   │   │               │   ├── CronService.java
│   │   │               │   ├── HttpHelper.java
│   │   │               │   ├── JobExecutionHistoryService.java
│   │   │               │   ├── JobReaderService.java
│   │   │               │   └── ShellExecutionHelper.java
│   │   │               └── utils/
│   │   │                   └── LoggingUtils.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-docker.yml
│   │       └── db/
│   │           └── changelog/
│   │               └── db.changelog-master.yaml
├── DSL/
│   └── samples/
│       ├── http/
│       │   ├── api-status.yaml
│       │   ├── delete-cleanup.yaml
│       │   ├── external-service.yaml
│       │   ├── health-check.yaml
│       │   ├── manual-trigger.yaml
│       │   ├── post-webhook.yaml
│       │   ├── put-update.yaml
│       │   └── time-bounded.yaml
│       ├── shell/
│       │   ├── backup.yaml
│       │   ├── cleanup-temp.yaml
│       │   ├── generate-report.yaml
│       │   ├── hello-world.yaml
│       │   ├── list-files.yaml
│       │   ├── manual-script.yaml
│       │   ├── process-data.yaml
│       │   ├── seasonal-maintenance.yaml
│       │   └── system-info.yaml
│       ├── schedules/
│       │   └── examples.yaml
│       └── README.md
├── scripts/
│   └── samples/
│       ├── backup.sh
│       ├── cleanup.sh
│       ├── generate_report.sh
│       ├── hello_world.sh
│       ├── list_files.sh
│       ├── maintenance.sh
│       ├── manual_task.sh
│       ├── process_data.sh
│       ├── system_info.sh
│       └── README.md
├── docs/
│   ├── architecture/
│   │   ├── overview.md
│   │   ├── data-flow.md
│   │   └── file-structure.md
│   ├── reference/
│   │   └── openapi.yaml
│   ├── how-to/
│   │   ├── create-http-job.md
│   │   ├── create-shell-job.md
│   │   └── deploy-production.md
│   ├── DEPLOYMENT_INFO.md
│   ├── GETTING_STARTED.md
│   └── PROJECT_STRUCTURE.md
├── examples/
│   ├── basic-http-job/
│   ├── basic-shell-job/
│   └── advanced-scheduling/
├── db/
│   └── init-db.sql
├── gradle/
│   └── wrapper/
├── .claude/
├── .git/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── Dockerfile
├── .dockerignore
├── docker-compose.yml
├── README.md
├── CHANGELOG.md
├── LICENSE
├── CONTRIBUTING.md
└── .gitignore
```

## Directory Purpose

### `/src/main/java/ee/buerostack/cronmanager/`
Main application source code organized by layers.

#### `/configuration/`
Spring Boot configuration classes:
- **ApplicationProperties.java** - Application settings and properties binding
- **CORSConfiguration.java** - Cross-Origin Resource Sharing configuration
- **JacksonConfiguration.java** - JSON serialization/deserialization settings
- **QuartzSchedulerConfig.java** - Quartz scheduler configuration

#### `/controllers/`
REST API endpoints:
- **CronController.java** - Job management REST API

#### `/domain/`
Domain objects and DTOs:
- **HeartBeatInfo.java** - Health check information model

#### `/model/`
Data models and entities:
- **HttpRequestJob.java** - Quartz job for HTTP requests
- **JobExecutionHistory.java** - JPA entity for execution history
- **ShellExecuteJob.java** - Quartz job for shell execution
- **YamlJob.java** - Job definition from YAML

#### `/repository/`
Data access layer:
- **JobExecutionHistoryRepository.java** - JPA repository for execution history

#### `/services/`
Business logic layer:
- **CronService.java** - Core scheduling service
- **HttpHelper.java** - HTTP request execution
- **JobExecutionHistoryService.java** - Execution history management
- **JobReaderService.java** - YAML job definition reader
- **ShellExecutionHelper.java** - Shell command execution

#### `/utils/`
Utility classes:
- **LoggingUtils.java** - Logging helpers

### `/src/main/resources/`
Application resources and configuration files.

- **application.yml** - Main application configuration
- **application-docker.yml** - Docker-specific configuration profile
- **db/changelog/** - Liquibase database migration scripts

### `/DSL/samples/`
Sample job definition files in YAML format.

- **http/** - HTTP request job examples
- **shell/** - Shell script job examples
- **schedules/** - Cron schedule pattern examples
- **README.md** - Documentation for job definitions

### `/scripts/samples/`
Sample shell scripts for job execution.

All scripts are executable and demonstrate various use cases:
- System information gathering
- Backup operations
- Data processing
- Cleanup tasks
- Report generation

### `/docs/`
Project documentation.

#### `/architecture/`
Architecture documentation:
- **overview.md** - High-level architecture overview
- **data-flow.md** - Data flow diagrams and sequences
- **file-structure.md** - This file

#### `/reference/`
API reference documentation:
- **openapi.yaml** - OpenAPI 3.x specification for REST API

#### `/how-to/`
Step-by-step guides:
- **create-http-job.md** - Creating HTTP request jobs
- **create-shell-job.md** - Creating shell script jobs
- **deploy-production.md** - Production deployment guide

Other documentation:
- **DEPLOYMENT_INFO.md** - Deployment information
- **GETTING_STARTED.md** - Getting started guide
- **PROJECT_STRUCTURE.md** - Project structure overview

### `/examples/`
Runnable code examples demonstrating usage:
- **basic-http-job/** - Basic HTTP job example
- **basic-shell-job/** - Basic shell job example
- **advanced-scheduling/** - Advanced scheduling patterns

Each example includes:
- README.md explaining the example
- All necessary files to run the example
- Expected output documentation

### `/db/`
Database initialization and migration files:
- **init-db.sql** - Initial database schema for PostgreSQL

### Root Files

- **build.gradle** - Gradle build configuration
- **settings.gradle** - Gradle settings
- **gradlew** / **gradlew.bat** - Gradle wrapper scripts
- **Dockerfile** - Container image definition
- **.dockerignore** - Docker build exclusions
- **docker-compose.yml** - Docker Compose configuration
- **README.md** - Project overview and quick start
- **CHANGELOG.md** - Version history and changes
- **LICENSE** - MIT License
- **CONTRIBUTING.md** - Contribution guidelines
- **.gitignore** - Git exclusions

## Key File Locations

### Configuration Files
- Application config: `src/main/resources/application.yml`
- Docker config: `src/main/resources/application-docker.yml`
- Build config: `build.gradle`
- Database migrations: `src/main/resources/db/changelog/`

### Job Definitions
- Job YAML files: `DSL/samples/**/*.yaml`
- Default location configured in `application.yml` as `configPath`

### Executable Scripts
- Shell scripts: `scripts/samples/*.sh`
- Must be executable (`chmod +x`)
- Referenced in job YAML files

### Documentation
- Architecture docs: `docs/architecture/`
- API reference: `docs/reference/openapi.yaml`
- User guides: `docs/how-to/`
- Examples: `examples/`

## Build Artifacts

Generated during build (excluded from git):

```
build/
├── classes/
├── libs/
│   └── cronmanager-0.1.0.jar
├── resources/
└── tmp/
```

## Docker Volumes

When running with Docker Compose:
- `./DSL/samples:/app/DSL` - Job definitions
- `./scripts/samples:/app/scripts` - Shell scripts
- `postgres-data:/var/lib/postgresql/data` - Database persistence

## File Naming Conventions

### Java Files
- Classes: PascalCase (e.g., `CronController.java`)
- Interfaces: PascalCase with descriptive suffix (e.g., `JobExecutionHistoryRepository.java`)
- Services: PascalCase ending with `Service` or `Helper`

### YAML Files
- Job definitions: kebab-case (e.g., `health-check.yaml`, `api-status.yaml`)
- Spring config: standard Spring naming (e.g., `application-docker.yml`)

### Shell Scripts
- snake_case with `.sh` extension (e.g., `hello_world.sh`, `system_info.sh`)
- Must be executable

### Documentation
- Markdown files: kebab-case (e.g., `data-flow.md`, `file-structure.md`)
- Special files: UPPERCASE (e.g., `README.md`, `CONTRIBUTING.md`)

## Extension Guidelines

### Adding a New Job Type
1. Create new model in `/model/` implementing Quartz `Job` interface
2. Update `JobReaderService` to parse new job type
3. Add helper service in `/services/` if needed
4. Update documentation in `/docs/`
5. Add example in `/examples/`

### Adding New Configuration
1. Update `ApplicationProperties.java` with new properties
2. Add properties to `application.yml`
3. Document in `/docs/GETTING_STARTED.md`

### Adding New Endpoints
1. Add methods to `CronController.java`
2. Update OpenAPI spec in `/docs/reference/openapi.yaml`
3. Add how-to guide in `/docs/how-to/`
