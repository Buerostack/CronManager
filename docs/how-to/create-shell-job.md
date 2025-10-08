# How to Create a Shell Script Job

This guide shows you how to create and schedule shell script execution jobs in CronManager.

## Overview

Shell jobs execute bash scripts on a schedule. Common use cases include:
- System maintenance tasks
- Backup operations
- Data processing pipelines
- Report generation
- Cleanup tasks
- Custom automation

## Basic Shell Job

### Step 1: Create Your Script

Create a bash script in `scripts/samples/`:

**File: `scripts/samples/my-task.sh`**

```bash
#!/bin/bash
echo "Task started at $(date)"
# Your logic here
echo "Task completed successfully"
exit 0
```

Make it executable:
```bash
chmod +x scripts/samples/my-task.sh
```

### Step 2: Create Job Definition

Create a YAML file in `DSL/samples/shell/`:

**File: `DSL/samples/shell/my-task.yaml`**

```yaml
my_task:
  trigger: "0 0 2 * * ?"  # Daily at 2 AM
  type: exec
  command: ./scripts/samples/my-task.sh
```

That's it! The job will execute daily at 2 AM.

## Job Configuration Options

### Required Fields

- `trigger` - Quartz cron expression for scheduling
- `type` - Must be `exec` for shell jobs
- `command` - Path to script or command to execute

### Optional Fields

- `allowedEnvs` - List of environment variables to pass to the script
- `startDate` - Job starts only after this date
- `endDate` - Job stops after this date

## Script Examples

### Simple Task Script

```bash
#!/bin/bash
# Simple task that logs a message
echo "Running scheduled task at $(date)"
exit 0
```

### Script with Error Handling

```bash
#!/bin/bash
set -e  # Exit on error

echo "Starting backup process..."

# Simulate backup
if mkdir -p /tmp/backups; then
    echo "Backup directory created"
else
    echo "ERROR: Failed to create backup directory" >&2
    exit 1
fi

echo "Backup completed successfully"
exit 0
```

### Script with Logging

```bash
#!/bin/bash
readonly LOG_FILE="/tmp/my-task.log"

log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1" | tee -a "$LOG_FILE"
}

log "Task started"
# Your logic here
sleep 2
log "Task processing..."
# More logic
log "Task completed"
exit 0
```

### Data Processing Script

```bash
#!/bin/bash
set -e

readonly INPUT_DIR="/tmp/input"
readonly OUTPUT_DIR="/tmp/output"

echo "Processing data files..."

# Create directories
mkdir -p "$INPUT_DIR" "$OUTPUT_DIR"

# Process files (example)
for file in "$INPUT_DIR"/*.txt; do
    if [ -f "$file" ]; then
        basename=$(basename "$file")
        echo "Processing $basename..."
        # Process file (example: convert to uppercase)
        tr '[:lower:]' '[:upper:]' < "$file" > "$OUTPUT_DIR/$basename"
    fi
done

echo "Processing complete"
exit 0
```

## Using Environment Variables

### Step 1: Define Variables in application.yml

Edit `src/main/resources/application.yml`:

```yaml
shell:
  environment:
    BACKUP_DIR: "/tmp/backups"
    RETENTION_DAYS: "7"
    DATABASE_NAME: "production"
    API_KEY: "your-api-key"
```

### Step 2: Whitelist Variables in Job Definition

**File: `DSL/samples/shell/backup-job.yaml`**

```yaml
backup_job:
  trigger: "0 0 2 * * ?"  # Daily at 2 AM
  type: exec
  command: ./scripts/samples/backup.sh
  allowedEnvs:
    - BACKUP_DIR
    - RETENTION_DAYS
    - DATABASE_NAME
```

Note: Only whitelisted variables are passed to the script for security.

### Step 3: Use Variables in Script

**File: `scripts/samples/backup.sh`**

```bash
#!/bin/bash
set -e

# Variables from environment (passed via allowedEnvs)
readonly BACKUP_DIR="${BACKUP_DIR:-/tmp/backups}"
readonly RETENTION_DAYS="${RETENTION_DAYS:-7}"

echo "Starting backup to $BACKUP_DIR"
echo "Retention period: $RETENTION_DAYS days"

# Create backup directory
mkdir -p "$BACKUP_DIR"

# Perform backup (example)
backup_file="$BACKUP_DIR/backup-$(date +%Y%m%d-%H%M%S).tar.gz"
echo "Creating backup: $backup_file"
# tar -czf "$backup_file" /path/to/data

# Cleanup old backups
find "$BACKUP_DIR" -name "backup-*.tar.gz" -mtime "+$RETENTION_DAYS" -delete

echo "Backup completed successfully"
exit 0
```

## Script Best Practices

### 1. Always Use Shebang

```bash
#!/bin/bash
```

### 2. Exit with Explicit Codes

```bash
# Success
exit 0

# Failure
exit 1
```

### 3. Use Error Handling

```bash
set -e  # Exit on error
set -u  # Exit on undefined variable
set -o pipefail  # Exit on pipe failure
```

### 4. Provide Logging

```bash
echo "Task started at $(date)"
echo "Processing data..."
echo "Task completed at $(date)"
```

### 5. Use Readonly Variables

```bash
readonly CONFIG_FILE="/etc/config.conf"
readonly OUTPUT_DIR="/tmp/output"
```

### 6. Validate Input

```bash
if [ ! -d "$INPUT_DIR" ]; then
    echo "ERROR: Input directory not found: $INPUT_DIR" >&2
    exit 1
fi
```

### 7. Make Scripts Executable

```bash
chmod +x scripts/samples/my-script.sh
```

## Testing Your Job

### 1. Test the Script Locally

```bash
# Run directly
./scripts/samples/my-task.sh

# Test with environment variables
BACKUP_DIR=/tmp/test RETENTION_DAYS=3 ./scripts/samples/backup.sh
```

### 2. Add to CronManager

```bash
# Copy files if needed
cp my-task.sh scripts/samples/
cp my-task.yaml DSL/samples/shell/

# Restart CronManager
docker-compose restart
```

### 3. Verify Job is Scheduled

```bash
curl http://localhost:9010/jobs
```

### 4. Test Manually

```bash
curl -X POST http://localhost:9010/execute/my-task/my_task
```

### 5. Check Logs

```bash
docker-compose logs -f cronmanager | grep my_task
```

## Common Patterns

### Cleanup Task

```yaml
cleanup_temp:
  trigger: "0 0 3 * * ?"  # Daily at 3 AM
  type: exec
  command: ./scripts/samples/cleanup.sh
  allowedEnvs:
    - TEMP_DIR
    - MAX_AGE_DAYS
```

**Script: `cleanup.sh`**
```bash
#!/bin/bash
set -e

readonly TEMP_DIR="${TEMP_DIR:-/tmp}"
readonly MAX_AGE_DAYS="${MAX_AGE_DAYS:-7}"

echo "Cleaning up files older than $MAX_AGE_DAYS days in $TEMP_DIR"
find "$TEMP_DIR" -type f -mtime "+$MAX_AGE_DAYS" -delete
echo "Cleanup completed"
exit 0
```

### Report Generation

```yaml
generate_report:
  trigger: "0 0 8 * * MON"  # Every Monday at 8 AM
  type: exec
  command: ./scripts/samples/generate_report.sh
  allowedEnvs:
    - REPORT_DIR
    - REPORT_FORMAT
```

**Script: `generate_report.sh`**
```bash
#!/bin/bash
set -e

readonly REPORT_DIR="${REPORT_DIR:-/tmp/reports}"
readonly REPORT_FORMAT="${REPORT_FORMAT:-pdf}"
readonly REPORT_FILE="$REPORT_DIR/weekly-report-$(date +%Y%m%d).$REPORT_FORMAT"

echo "Generating weekly report: $REPORT_FILE"
mkdir -p "$REPORT_DIR"

# Generate report (example)
echo "Report generated at $(date)" > "$REPORT_FILE"

echo "Report generation completed: $REPORT_FILE"
exit 0
```

### System Information Gathering

```yaml
system_info:
  trigger: "0 0 */6 * * ?"  # Every 6 hours
  type: exec
  command: ./scripts/samples/system_info.sh
```

**Script: `system_info.sh`**
```bash
#!/bin/bash
echo "=== System Information ==="
echo "Date: $(date)"
echo "Uptime: $(uptime)"
echo "Disk Usage:"
df -h
echo "Memory Usage:"
free -h
echo "========================="
exit 0
```

## Troubleshooting

### Script Not Found

**Check script location inside container**:
```bash
docker exec cronmanager ls -la /app/scripts/samples/
```

**Solution**: Verify script path in job definition matches actual location.

### Permission Denied

**Error**: `Permission denied: ./scripts/samples/my-script.sh`

**Solution**: Make script executable:
```bash
chmod +x scripts/samples/my-script.sh
# Rebuild container
docker-compose up -d --build
```

### Script Fails with Exit Code 1

**Check logs**:
```bash
docker-compose logs cronmanager | grep -A 20 my_task
```

**Common causes**:
- Syntax errors in script
- Missing dependencies
- File not found
- Environment variable not set

**Debug**: Run script manually in container:
```bash
docker exec -it cronmanager bash
cd /app
./scripts/samples/my-script.sh
```

### Environment Variables Not Available

**Error**: Variable is empty in script

**Check**:
1. Variable defined in `application.yml` under `shell.environment`
2. Variable whitelisted in job definition under `allowedEnvs`
3. Spelling matches exactly (case-sensitive)

**Example**:
```yaml
# application.yml
shell:
  environment:
    BACKUP_DIR: "/tmp/backups"  # Defined

# Job definition
backup_job:
  allowedEnvs:
    - BACKUP_DIR  # Whitelisted (exact match)
```

### Script Runs Forever

**Prevent infinite loops**:
```bash
# Add timeout to loops
timeout=60
counter=0
while [ $counter -lt $timeout ]; do
    # Your logic
    counter=$((counter + 1))
    sleep 1
done
```

**Stop manually**:
```bash
curl -X POST http://localhost:9010/stop/my-task/my_task
```

## Advanced Patterns

### Conditional Execution

```bash
#!/bin/bash
readonly DAY_OF_WEEK=$(date +%u)  # 1=Monday, 7=Sunday

if [ "$DAY_OF_WEEK" -eq 1 ]; then
    echo "It's Monday - running full backup"
    # Full backup logic
else
    echo "It's not Monday - running incremental backup"
    # Incremental backup logic
fi
exit 0
```

### Multi-Step Pipeline

```bash
#!/bin/bash
set -e

echo "Step 1: Download data"
# Download logic

echo "Step 2: Process data"
# Processing logic

echo "Step 3: Upload results"
# Upload logic

echo "Pipeline completed successfully"
exit 0
```

### Script with Retries

```bash
#!/bin/bash
set -e

readonly MAX_RETRIES=3
retry_count=0

while [ $retry_count -lt $MAX_RETRIES ]; do
    if perform_task; then
        echo "Task succeeded"
        exit 0
    else
        retry_count=$((retry_count + 1))
        echo "Attempt $retry_count failed, retrying..."
        sleep 5
    fi
done

echo "Task failed after $MAX_RETRIES attempts"
exit 1
```

## Security Considerations

### 1. Environment Variable Whitelisting

Only explicitly whitelisted variables are passed to scripts:

```yaml
my_job:
  allowedEnvs:
    - SAFE_VAR_1
    - SAFE_VAR_2
  # SENSITIVE_VAR won't be accessible even if defined
```

### 2. Avoid Hardcoded Secrets

**Bad**:
```bash
API_KEY="hardcoded_secret_12345"
```

**Better**: Use environment variables
```bash
API_KEY="${API_KEY:-}"
if [ -z "$API_KEY" ]; then
    echo "ERROR: API_KEY not set" >&2
    exit 1
fi
```

### 3. Validate Paths

```bash
if [[ "$FILE_PATH" != /safe/path/* ]]; then
    echo "ERROR: Invalid path" >&2
    exit 1
fi
```

### 4. Non-Root Container

CronManager runs as non-root user `cronmanager`. Scripts cannot:
- Modify system files
- Install packages
- Bind to privileged ports

## Next Steps

- Learn about [HTTP jobs](create-http-job.md)
- Explore [advanced scheduling patterns](../../examples/advanced-scheduling/)
- Review the [shell job samples](../../DSL/samples/shell/)
- Check the [script samples](../../scripts/samples/)
