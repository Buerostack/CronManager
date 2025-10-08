# Getting Started with CronManager

This guide will help you get CronManager up and running in minutes.

## Prerequisites

- Docker installed ([Get Docker](https://docs.docker.com/get-docker/))
- Docker Compose installed (usually comes with Docker Desktop)

That's all you need!

## Installation

### Option 1: Using the start script (Recommended)

```bash
# Clone the repository
git clone https://github.com/buerostack/CronManager.git
cd CronManager

# Run the start script
./start.sh
```

### Option 2: Using Docker Compose directly

```bash
# Clone the repository
git clone https://github.com/buerostack/CronManager.git
cd CronManager

# Build and run
docker-compose up --build

# Or run in detached mode (background)
docker-compose up -d --build
```

### Option 3: Build Docker image manually

```bash
# Build the image
docker build -t cronmanager:latest .

# Run the container
docker run -d \
  --name cronmanager \
  -p 9010:8080 \
  -v $(pwd)/DSL:/app/DSL:ro \
  -v $(pwd)/scripts:/app/scripts:ro \
  cronmanager:latest
```

## Verify Installation

Once the container is running, verify everything works:

### 1. Check the health endpoint
```bash
curl http://localhost:9010/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### 2. List all jobs
```bash
curl http://localhost:9010/jobs/
```

You should see a list of sample jobs organized by group.

### 3. View running jobs
```bash
curl http://localhost:9010/running/
```

## Your First Job

### Create an HTTP Monitoring Job

1. Create a new file `DSL/samples/my-first-job.yaml`:

```yaml
my_health_check:
  trigger: "0 */5 * * * ?"  # Every 5 minutes
  type: http
  method: GET
  url: https://httpbin.org/status/200
```

2. Restart the container:
```bash
docker-compose restart
```

3. Verify your job is loaded:
```bash
curl http://localhost:9010/jobs/my-first-job
```

4. Execute it manually:
```bash
curl -X POST http://localhost:9010/execute/my-first-job/my_health_check
```

### Create a Shell Script Job

1. Create a script `scripts/samples/hello.sh`:

```bash
#!/bin/bash
echo "Hello from CronManager!"
echo "Current time: $(date)"
exit 0
```

2. Make it executable:
```bash
chmod +x scripts/samples/hello.sh
```

3. Add the job to `DSL/samples/my-first-job.yaml`:

```yaml
my_hello_job:
  trigger: "0 */10 * * * ?"  # Every 10 minutes
  type: exec
  command: ./scripts/samples/hello.sh
```

4. Restart and test:
```bash
docker-compose restart
curl -X POST http://localhost:9010/execute/my-first-job/my_hello_job
```

## Common Tasks

### View Logs

```bash
# Follow logs in real-time
docker-compose logs -f

# View last 100 lines
docker-compose logs --tail=100

# View logs for specific service
docker logs -f cronmanager
```

### Stop CronManager

```bash
# Stop and remove containers
docker-compose down

# Stop but keep containers
docker-compose stop
```

### Update CronManager

```bash
# Pull latest changes
git pull origin main

# Rebuild and restart
docker-compose up --build -d
```

### Access Container Shell

```bash
docker exec -it cronmanager sh
```

## Understanding Cron Expressions

CronManager uses Quartz cron format:

```
 ┌───────────── second (0-59)
 │ ┌───────────── minute (0-59)
 │ │ ┌───────────── hour (0-23)
 │ │ │ ┌───────────── day of month (1-31)
 │ │ │ │ ┌───────────── month (1-12)
 │ │ │ │ │ ┌───────────── day of week (0-7) (0 or 7 is Sunday)
 │ │ │ │ │ │
 * * * * * *
```

### Examples

| Expression | Description |
|------------|-------------|
| `0 * * * * ?` | Every minute |
| `0 */5 * * * ?` | Every 5 minutes |
| `0 0 * * * ?` | Every hour |
| `0 0 9 * * ?` | Every day at 9 AM |
| `0 0 9 ? * MON-FRI` | Weekdays at 9 AM |
| `0 0 0 1 * ?` | First day of every month |
| `0 0 0 ? * SUN` | Every Sunday at midnight |
| `0 0 6,18 * * ?` | Twice daily at 6 AM and 6 PM |

### Manual Trigger (No Schedule)

Use `off` or `false` for the trigger to disable automatic scheduling:

```yaml
manual_job:
  trigger: off
  type: http
  method: GET
  url: https://api.example.com/endpoint
```

Execute via API:
```bash
curl -X POST http://localhost:9010/execute/group-name/manual_job
```

## API Reference Quick Guide

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/jobs/` | GET | List all jobs |
| `/jobs/{group}` | GET | List jobs in group |
| `/running/` | GET | List running jobs |
| `/running/{group}` | GET | List running jobs in group |
| `/execute/{group}/{job}` | POST | Execute a job |
| `/stop/{group}/{job}` | POST | Stop a job |
| `/actuator/health` | GET | Health check |

## Troubleshooting

### Jobs Not Loading

**Problem:** Jobs don't appear in `/jobs/` endpoint

**Solution:**
1. Check YAML syntax:
   ```bash
   # Install yamllint
   pip install yamllint

   # Validate files
   yamllint DSL/samples/*.yaml
   ```

2. Check logs for errors:
   ```bash
   docker-compose logs cronmanager | grep -i error
   ```

### Scripts Not Executing

**Problem:** Shell jobs fail to run

**Solution:**
1. Verify script is executable:
   ```bash
   chmod +x scripts/samples/your-script.sh
   ```

2. Check script path in job definition:
   ```yaml
   command: ./scripts/samples/your-script.sh  # Correct
   # NOT: /app/scripts/samples/your-script.sh
   ```

3. Verify script has proper shebang:
   ```bash
   #!/bin/bash
   ```

### Container Won't Start

**Problem:** Docker container fails to start

**Solution:**
1. Check Docker logs:
   ```bash
   docker logs cronmanager
   ```

2. Rebuild without cache:
   ```bash
   docker-compose build --no-cache
   docker-compose up
   ```

3. Verify port 9010 is available:
   ```bash
   lsof -i :9010
   # or
   netstat -an | grep 9010
   ```

## Next Steps

- Read the [full documentation](DSL/samples/README.md)
- Explore [sample jobs](DSL/samples/)
- Check out [sample scripts](scripts/samples/)
- Review the [API documentation](README.md#-api-endpoints)

## Getting Help

- 📖 [Full Documentation](README.md)
- 🐛 [Report Issues](https://github.com/buerostack/CronManager/issues)
- 💬 [Discussions](https://github.com/buerostack/CronManager/discussions)

---

Happy scheduling! 🎉
