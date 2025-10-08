# CronManager

## Origin

Originally developed at **Information System Authority of Estonia** (Riigi Infosüsteemi Amet, RIA) as part of the **[Bürokratt](https://github.com/buerokratt)** project.

- **Original Repository**: [https://github.com/buerokratt/CronManager](https://github.com/buerokratt/CronManager)
- **Original Development**: Since 2023
- **Original Team**: [Bürokratt team](https://github.com/buerokratt)

## Maintenance

This repository is maintained by **[Rainer Türner](https://www.linkedin.com/in/rainer-t%C3%BCrner-aba66274/)** (architect and development lead of the original project) since October 2, 2025, under the **Buerostack** organization to continue active development without affecting the owner of Bürokratt's version of CronManager.

- **Repository**: https://github.com/Buerostack/CronManager
- **Maintained by**: Rainer Türner
- **Project**: Buerostack
- **Status**: Active Development

---

A lightweight, Docker-ready cron-based job scheduler. Schedule and manage HTTP requests and shell script executions with simple YAML configurations.

## About

CronManager is a Quartz-based job scheduling service built with Spring Boot that enables you to orchestrate HTTP requests and shell script executions using simple YAML configuration files. Designed for containerized environments, it provides a RESTful API for job management and supports cron expressions for flexible scheduling.

## Quick Start

### Prerequisites
- Docker and Docker Compose installed
- That's it!

### Get started in under 5 minutes

```bash
# Clone the repository
git clone https://github.com/Buerostack/CronManager.git
cd CronManager

# Build and run
docker-compose up --build

# Or run in detached mode
docker-compose up -d --build
```

The application will be available at `http://localhost:9010`

### Verify it's running

```bash
# Check health
curl http://localhost:9010/actuator/health

# List all jobs
curl http://localhost:9010/jobs

# View running jobs
curl http://localhost:9010/running
```

## Installation

See [Quick Start](#quick-start) above for Docker-based installation.

For local development without Docker:

```bash
# Clone the repository
git clone https://github.com/Buerostack/CronManager.git
cd CronManager

# Build the application
./gradlew build

# Run locally
./gradlew bootRun
```

The application will start on port 8080 by default.

## Basic Usage

CronManager executes jobs defined in YAML files located in the `DSL/samples/` directory. Jobs can be HTTP requests or shell script executions.

**Example: Schedule an HTTP health check**

Create `DSL/samples/my-jobs.yaml`:
```yaml
health_check:
  trigger: "0 */5 * * * ?"  # Every 5 minutes
  type: http
  method: GET
  url: https://api.example.com/health
```

**Example: Run a shell script daily**

Create `DSL/samples/my-jobs.yaml`:
```yaml
daily_backup:
  trigger: "0 0 2 * * ?"  # Daily at 2 AM
  type: exec
  command: ./scripts/samples/backup.sh
```

Restart the application to load new jobs:
```bash
docker-compose restart
```

## Documentation

- **[Getting Started Guide](docs/GETTING_STARTED.md)** - Detailed setup and configuration
- **[Project Structure](docs/PROJECT_STRUCTURE.md)** - Codebase organization
- **[Deployment Information](docs/DEPLOYMENT_INFO.md)** - Production deployment guide
- **[Architecture Documentation](docs/architecture/)** - System architecture and design
- **[DSL Samples](DSL/samples/README.md)** - Job definition examples
- **[Script Samples](scripts/samples/README.md)** - Shell script examples
- **[API Reference](docs/reference/openapi.yaml)** - OpenAPI specification

## Features

- **HTTP Jobs**: Execute GET, POST, PUT, DELETE, PATCH requests on schedule
- **Shell Jobs**: Run shell scripts with environment variables
- **Cron Scheduling**: Full Quartz cron expression support
- **Manual Triggers**: Execute jobs on-demand via REST API
- **Time Boundaries**: Set start/end dates for seasonal jobs
- **Docker Ready**: Instant deployment with Docker Compose
- **RESTful API**: Complete job management via HTTP endpoints

## 📁 Project Structure

```
CronManager/
├── db/                       # Database initialization files
├── docs/                     # Project documentation
├── DSL/samples/              # Sample job definitions
│   ├── http/                 # HTTP request jobs
│   ├── shell/                # Shell script jobs
│   └── schedules/            # Schedule examples
├── scripts/samples/          # Sample shell scripts
│   ├── hello_world.sh
│   ├── system_info.sh
│   └── backup.sh
├── src/                      # Java source code
├── Dockerfile                # Docker configuration
└── docker-compose.yml        # Docker Compose setup
```

## 🔧 Configuration

### Job Definition (YAML)

**HTTP Job:**
```yaml
health_check:
  trigger: "0 */5 * * * ?"  # Every 5 minutes
  type: http
  method: GET
  url: https://api.example.com/health
```

**Shell Job:**
```yaml
backup_job:
  trigger: "0 0 2 * * ?"  # Daily at 2 AM
  type: exec
  command: ./scripts/samples/backup.sh
  allowedEnvs:
    - BACKUP_DIR
    - RETENTION_DAYS
```

### Cron Expression Format

Quartz format: `second minute hour day-of-month month day-of-week`

Examples:
- `0 * * * * ?` - Every minute
- `0 */5 * * * ?` - Every 5 minutes
- `0 0 9 * * ?` - Daily at 9 AM
- `0 0 9 ? * MON-FRI` - Weekdays at 9 AM

## 🌐 API Endpoints

### List all jobs
```bash
curl http://localhost:9010/jobs
```

### Execute a job manually
```bash
# Example:
curl -X POST http://localhost:9010/execute/http-monitoring/health_check_simple
```

### Stop a running job
```bash
# Example:
curl -X POST http://localhost:9010/stop/http-monitoring/health_check_simple
```

### View running jobs
```bash
curl http://localhost:9010/running
```

### Health check
```bash
curl http://localhost:9010/actuator/health
```

## 🎯 Usage Examples

### 1. Create a custom HTTP job

Create `DSL/samples/my-jobs.yaml`:
```yaml
my_api_check:
  trigger: "0 */10 * * * ?"
  type: http
  method: GET
  url: https://my-api.com/status
```

Restart the container:
```bash
docker-compose restart
```

### 2. Create a custom shell script job

Create `scripts/samples/my-script.sh`:
```bash
#!/bin/bash
echo "Running custom task at $(date)"
# Your logic here
exit 0
```

Make it executable:
```bash
chmod +x scripts/samples/my-script.sh
```

Add to `DSL/samples/my-jobs.yaml`:
```yaml
my_task:
  trigger: "0 0 * * * ?"
  type: exec
  command: ./scripts/samples/my-script.sh
```

### 3. Execute a job manually

```bash
curl -X POST http://localhost:9010/execute/my-jobs/my_task
```

## 🛠️ Development

### Build locally
```bash
./gradlew build
```

### Run without Docker
```bash
./gradlew bootRun
```

### View logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f cronmanager
```

## 📦 Environment Variables

Configure in `docker-compose.yml` or `application-docker.yml`:

- `SPRING_PROFILES_ACTIVE` - Active Spring profile (default: docker)
- `TZ` - Timezone (default: Europe/Tallinn)
- Shell environment variables for scripts (configured in application.yml)

## 🔒 Security Notes

- Scripts must be explicitly whitelisted in job definitions (`allowedEnvs`)
- Container runs as non-root user `cronmanager`
- Only configured environment variables are passed to shell scripts
- Review all job definitions before deployment

## 📝 Sample Jobs Included

The project includes ready-to-use samples:

**HTTP Jobs:**
- Health monitoring
- API status checks
- Webhook triggers
- Various HTTP methods

**Shell Jobs:**
- System information gathering
- Backup simulations
- Data processing examples
- Cleanup tasks
- Report generation

See `DSL/samples/README.md` and `scripts/samples/README.md` for details.

## Contributing

Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on how to contribute to this project.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🔗 Links

- [Buerostack Project](https://github.com/Buerostack)
- [Documentation](DSL/samples/README.md)
- [Issue Tracker](https://github.com/Buerostack/CronManager/issues)

## 🆘 Troubleshooting

### Jobs not loading
```bash
# Check logs
docker-compose logs -f cronmanager

# Verify DSL files
ls -la DSL/samples/
```

### Container fails to start
```bash
# Rebuild without cache
docker-compose down
docker-compose up --build --force-recreate
```

### Scripts not executing
```bash
# Make scripts executable
chmod +x scripts/samples/*.sh

# Check permissions in container
docker exec cronmanager ls -la /app/scripts/samples/
```

---

**Maintained by [Rainer Türner](https://www.linkedin.com/in/rainer-t%C3%BCrner-aba66274/) • Part of the [Buerostack](https://github.com/Buerostack) project**
