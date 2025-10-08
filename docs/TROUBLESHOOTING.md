# Troubleshooting Guide

This guide covers common issues and their solutions for CronManager.

## Table of Contents

- [Installation Issues](#installation-issues)
- [Job Loading Issues](#job-loading-issues)
- [Job Execution Issues](#job-execution-issues)
- [Script Execution Issues](#script-execution-issues)
- [Container Issues](#container-issues)
- [Performance Issues](#performance-issues)
- [Network Issues](#network-issues)

## Installation Issues

### Container Won't Start

**Symptoms**: Docker container fails to start or exits immediately

**Check logs**:
```bash
docker-compose logs cronmanager
```

**Common causes and solutions**:

1. **Database connection failed**
   ```bash
   # Check if PostgreSQL is running
   docker-compose ps postgres

   # Check database logs
   docker-compose logs postgres

   # Verify database credentials in docker-compose.yml
   ```

2. **Port already in use**
   ```bash
   # Check what's using port 9010
   sudo lsof -i :9010

   # Change port in docker-compose.yml
   ports:
     - "9011:8080"  # Use different external port
   ```

3. **Invalid configuration**
   ```bash
   # Check application.yml syntax
   docker-compose logs cronmanager | grep -i "error\|exception"
   ```

### Build Fails

**Rebuild without cache**:
```bash
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```

**Check Docker resources**:
```bash
docker system df
docker system prune  # Clean up if needed
```

## Job Loading Issues

### Jobs Not Loading

**Symptoms**: Jobs don't appear when calling `/jobs` endpoint

**Check DSL directory**:
```bash
# Inside container
docker exec cronmanager ls -la /app/DSL/samples/

# From host
ls -la DSL/samples/
```

**Verify YAML syntax**:
```bash
# Install yamllint if needed
sudo apt-get install yamllint

# Check syntax
yamllint DSL/samples/*.yaml
```

**Check logs for errors**:
```bash
docker-compose logs cronmanager | grep -i "error reading\|failed to load\|yaml"
```

**Reload jobs without restart**:
```bash
curl -X POST http://localhost:9010/reload/
```

### Jobs Not Showing in Specific Group

**List all jobs**:
```bash
curl http://localhost:9010/jobs | jq
```

**Check group name**:
- Group name = YAML filename without extension
- Case-sensitive
- Use dashes, not underscores (e.g., `http-monitoring`, not `http_monitoring`)

## Job Execution Issues

### Job Not Executing on Schedule

**Verify job is scheduled**:
```bash
curl http://localhost:9010/jobs | jq '.[] | select(.jobName=="your_job_name")'
```

**Check cron expression**:
- Use [crontab.guru](https://crontab.guru/) for validation (add seconds field for Quartz)
- Ensure day-of-month and day-of-week don't conflict

**Check time boundaries**:
```bash
# If using startDate/endDate, verify dates are correct
# Format: "YYYY-MM-DDTHH:mm:ss"
```

**Check timezone**:
```bash
# Container timezone (should match docker-compose.yml)
docker exec cronmanager date

# Expected: TZ from docker-compose.yml (default: Europe/Tallinn)
```

**Trigger manually to test**:
```bash
curl -X POST http://localhost:9010/execute/{filename}/{jobname}
```

### Job Executes But Fails

**Check execution history**:
```bash
docker-compose logs cronmanager | grep "your_job_name"
```

**For HTTP jobs**:
- Verify URL is accessible from container
- Check authentication headers
- Verify request body format

**For shell jobs**:
- See [Script Execution Issues](#script-execution-issues) below

## Script Execution Issues

### Script Not Found

**Error**: `./scripts/samples/my-script.sh: No such file or directory`

**Verify script location**:
```bash
# Inside container
docker exec cronmanager ls -la /app/scripts/samples/

# From host
ls -la scripts/samples/
```

**Check volume mount**:
```bash
docker inspect cronmanager | grep -A 5 "Mounts"
```

### Permission Denied

**Error**: `Permission denied: ./scripts/samples/my-script.sh`

**Make script executable**:
```bash
chmod +x scripts/samples/my-script.sh

# Rebuild container
docker-compose up -d --build
```

**Verify permissions in container**:
```bash
docker exec cronmanager ls -la /app/scripts/samples/
# Should show: -rwxr-xr-x (executable)
```

### Script Fails with Exit Code

**Check script output**:
```bash
docker-compose logs cronmanager | grep -A 20 "your_script_name"
```

**Run script manually in container**:
```bash
docker exec -it cronmanager bash
cd /app
./scripts/samples/my-script.sh
```

**Common issues**:

1. **Syntax errors**
   ```bash
   # Check bash syntax
   bash -n scripts/samples/my-script.sh
   ```

2. **Missing shebang**
   ```bash
   # Add to top of script
   #!/bin/bash
   ```

3. **Missing dependencies**
   ```bash
   # Install in Dockerfile if needed
   RUN apk add --no-cache curl jq
   ```

### Environment Variables Not Available

**Error**: Variable is empty in script

**Checklist**:
1. Variable defined in `application.yml` under `shell.environment`
2. Variable whitelisted in job definition under `allowedEnvs`
3. Spelling matches exactly (case-sensitive)

**Example**:
```yaml
# application.yml
shell:
  environment:
    BACKUP_DIR: "/tmp/backups"

# Job definition
backup_job:
  allowedEnvs:
    - BACKUP_DIR  # Must match exactly
```

**Debug environment**:
```bash
# Add to script to see available variables
env | sort
```

## Container Issues

### Container Keeps Restarting

**Check restart policy**:
```bash
docker inspect cronmanager | grep -A 2 "RestartPolicy"
```

**View exit code**:
```bash
docker ps -a | grep cronmanager
```

**Check health status**:
```bash
docker inspect --format='{{.State.Health.Status}}' cronmanager
```

### Cannot Access Application

**Verify container is running**:
```bash
docker-compose ps
```

**Check port mapping**:
```bash
docker port cronmanager
# Should show: 8080/tcp -> 0.0.0.0:9010
```

**Test from inside container**:
```bash
docker exec cronmanager curl -f http://localhost:8080/actuator/health
```

**Test from host**:
```bash
curl http://localhost:9010/actuator/health
```

**Check firewall**:
```bash
sudo ufw status
# Ensure port 9010 is allowed if firewall is enabled
```

## Performance Issues

### High Memory Usage

**Check resource usage**:
```bash
docker stats cronmanager
```

**Increase memory limit**:
```yaml
# docker-compose.yml
services:
  cronmanager:
    deploy:
      resources:
        limits:
          memory: 1G
```

**Adjust JVM settings**:
```yaml
environment:
  - JAVA_OPTS=-Xms256m -Xmx512m
```

### Jobs Running Slowly

**Check concurrent jobs**:
```bash
curl http://localhost:9010/running
```

**Check thread pool size** (Quartz configuration):
```yaml
# application.yml
quartz:
  properties:
    org.quartz.threadPool.threadCount: 10
```

**Get thread dump**:
```bash
docker exec cronmanager jstack 1 > thread-dump.txt
```

## Network Issues

### HTTP Jobs Fail to Connect

**Test from container**:
```bash
docker exec cronmanager curl -v https://api.example.com/endpoint
```

**Check DNS resolution**:
```bash
docker exec cronmanager nslookup api.example.com
```

**Check network mode**:
```bash
docker inspect cronmanager | grep -A 5 "NetworkMode"
```

### Cannot Access External APIs

**Common causes**:

1. **Firewall blocking outbound requests**
   ```bash
   # Check iptables rules
   sudo iptables -L -n
   ```

2. **Proxy configuration needed**
   ```yaml
   # docker-compose.yml
   environment:
     - HTTP_PROXY=http://proxy.example.com:8080
     - HTTPS_PROXY=http://proxy.example.com:8080
   ```

3. **SSL certificate issues**
   ```bash
   # Test SSL
   docker exec cronmanager openssl s_client -connect api.example.com:443
   ```

## Database Issues

### Connection Failures

**Check database is running**:
```bash
docker-compose ps postgres
```

**Test connection**:
```bash
docker exec -it postgres psql -U cronmanager -d cronmanager
```

**Check connection string**:
```yaml
# application-docker.yml
spring:
  datasource:
    url: jdbc:postgresql://postgres:5432/cronmanager
    # Note: use service name 'postgres', not 'localhost'
```

### Migration Failures

**Check Liquibase logs**:
```bash
docker-compose logs cronmanager | grep -i liquibase
```

**Manually run migrations**:
```bash
# Access database
docker exec -it postgres psql -U cronmanager -d cronmanager

# Check migration status
SELECT * FROM databasechangelog ORDER BY dateexecuted DESC LIMIT 5;
```

## Getting More Help

### Enable Debug Logging

```yaml
# application.yml
logging:
  level:
    ee.buerostack.cronmanager: DEBUG
    org.quartz: DEBUG
```

### Collect Diagnostic Information

```bash
# System info
docker version
docker-compose version

# Container info
docker-compose ps
docker-compose logs --tail=100 cronmanager > cronmanager.log

# Application info
curl http://localhost:9010/actuator/health
curl http://localhost:9010/jobs > jobs.json
```

### Report an Issue

If you can't resolve the issue:

1. Check [existing issues](https://github.com/Buerostack/CronManager/issues)
2. Create a new issue with:
   - CronManager version
   - Docker version
   - Steps to reproduce
   - Error logs
   - Expected vs actual behavior

### Additional Resources

- [Getting Started Guide](GETTING_STARTED.md)
- [HTTP Jobs Guide](how-to/create-http-job.md)
- [Shell Jobs Guide](how-to/create-shell-job.md)
- [Production Deployment](how-to/deploy-production.md)
- [Architecture Overview](architecture/overview.md)
