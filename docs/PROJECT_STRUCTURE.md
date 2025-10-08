# Project Structure

CronManager follows a clean, organized directory structure for easy navigation and maintenance.

## Root Directory

```
CronManager/
├── db/                          # Database initialization files
│   └── init-db.sql              # Legacy DB init (replaced by Liquibase)
│
├── docs/                        # Project documentation
│   ├── DEPLOYMENT_INFO.md       # Deployment guidelines
│   ├── GETTING_STARTED.md       # Quick start guide
│   ├── CLAUDE.md                # AI assistant notes
│   └── PROJECT_STRUCTURE.md     # This file
│
├── DSL/                         # Job definition files (YAML)
│   └── samples/
│       ├── http/                # HTTP request jobs
│       │   ├── monitoring.yaml
│       │   └── advanced.yaml
│       ├── shell/               # Shell script jobs
│       │   ├── basic.yaml
│       │   └── advanced.yaml
│       ├── schedules/           # Schedule pattern examples
│       │   └── examples.yaml
│       └── README.md
│
├── scripts/                     # Shell scripts for jobs
│   └── samples/
│       ├── hello_world.sh
│       ├── system_info.sh
│       ├── backup.sh
│       └── ...
│
├── src/                         # Java source code
│   ├── main/
│   │   ├── java/
│   │   │   └── ee/buerostack/cronmanager/
│   │   │       ├── configuration/    # Spring configuration
│   │   │       ├── controllers/      # REST API controllers
│   │   │       ├── domain/           # Domain models
│   │   │       ├── model/            # Job models & entities
│   │   │       ├── repository/       # Data repositories
│   │   │       ├── services/         # Business logic
│   │   │       ├── utils/            # Utility classes
│   │   │       └── CronManagerApplication.java
│   │   └── resources/
│   │       ├── db/changelog/         # Liquibase migrations
│   │       ├── application.yml       # Default configuration
│   │       └── application-docker.yml # Docker configuration
│   └── test/                    # Test files
│
├── gradle/                      # Gradle wrapper files
│   └── wrapper/
│
├── build.gradle                 # Gradle build configuration
├── settings.gradle              # Gradle project settings
├── gradlew                      # Gradle wrapper script (Unix)
├── gradlew.bat                  # Gradle wrapper script (Windows)
│
├── Dockerfile                   # Application container definition
├── docker-compose.yml           # Multi-container orchestration
├── .dockerignore                # Docker build exclusions
├── README.md                    # Main project documentation
├── CHANGELOG.md                 # Version history
├── LICENSE                      # Project license
└── .gitignore                   # Git exclusions
```

## Key Directories Explained

### `/db`
Database initialization files:
- **init-db.sql**: Legacy database initialization (now handled by Liquibase)

### `/docs`
All project documentation:
- **GETTING_STARTED.md**: Quick start guide for new users
- **DEPLOYMENT_INFO.md**: Production deployment instructions
- **PROJECT_STRUCTURE.md**: This file - explains the project layout

### `/DSL/samples`
Job definition files organized by type:
- **http/**: HTTP request jobs (GET, POST, PUT, DELETE)
- **shell/**: Shell script execution jobs
- **schedules/**: Various cron schedule pattern examples

Jobs are automatically loaded from subdirectories. Group names are derived from the directory path (e.g., `http/monitoring.yaml` → group: `http-monitoring`).

### `/scripts/samples`
Executable shell scripts that can be called by shell-type jobs defined in DSL files.

### `/src/main/java/ee/buerostack/cronmanager`
Java application source code:
- **configuration/**: Spring Boot configuration classes
- **controllers/**: REST API endpoints (`/jobs`, `/execute`, etc.)
- **model/**: Job models (HttpRequestJob, ShellExecuteJob, JobExecutionHistory)
- **repository/**: Spring Data JPA repositories
- **services/**: Business logic (JobReaderService, CronService, HttpHelper)

### `/src/main/resources/db/changelog`
Liquibase database migration files:
- **db.changelog-master.yaml**: Main changelog defining all database changes
- Automatically runs on application startup
- Creates TimescaleDB hypertables, indexes, continuous aggregates

## Quick Navigation

| I want to...                          | Go to...                              |
|---------------------------------------|---------------------------------------|
| Add a new HTTP job                    | `DSL/samples/http/`                   |
| Add a new shell script job            | `DSL/samples/shell/` + `scripts/`     |
| Modify API endpoints                  | `src/main/java/.../controllers/`      |
| Change job loading logic              | `src/main/java/.../services/JobReaderService.java` |
| Update database schema                | `src/main/resources/db/changelog/`    |
| Configure Docker deployment           | `docker-compose.yml`                  |
| Read documentation                    | `docs/` or `README.md`                |

## Running the Application

```bash
# Quick start with Docker Compose
docker-compose up --build

# Or with Gradle (local development)
./gradlew bootRun
```

## Development Workflow

1. **Add a job**: Create YAML file in `DSL/samples/{type}/`
2. **Add a script**: Create `.sh` file in `scripts/samples/`
3. **Build**: `./gradlew build`
4. **Run**: `docker-compose up --build`
5. **Test API**: `curl http://localhost:9010/jobs/`

## Notes

- All paths are relative to the project root
- Docker files are in root directory (industry standard)
- Documentation is centralized in `/docs`
- DSL files support nested directories with automatic group naming
- Database migrations run automatically via Liquibase on startup
