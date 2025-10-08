# CronManager Sample Scripts

This directory contains sample shell scripts that can be executed by CronManager jobs.

## Sample Scripts

### hello_world.sh
A simple greeting script that displays:
- Current timestamp
- Hostname
- Basic system information

**Usage:** Can be run every few minutes to verify job execution.

### system_info.sh
Comprehensive system information gathering script that displays:
- Operating system details
- System uptime
- Disk usage
- Memory usage
- Process count

**Usage:** Run periodically (e.g., every 6 hours) to monitor system health.

### list_files.sh
Directory listing script that shows:
- Current working directory
- Directory contents
- File and directory counts

**Usage:** Run daily to track file system changes.

### manual_task.sh
Example of a manually-triggered task:
- Only runs when explicitly triggered via API
- Can accept parameters
- Demonstrates parameter passing

**Usage:** Trigger via API with optional parameters:
```bash
curl -X POST http://localhost:9010/execute/04-shell-basic/manual_script -d "params=test_value"
```

### backup.sh
Simulated backup script demonstrating:
- Environment variable usage (BACKUP_DIR, RETENTION_DAYS)
- Multi-step backup process
- Statistics reporting

**Environment Variables:**
- `BACKUP_DIR`: Directory for backup storage (default: /tmp/backups)
- `RETENTION_DAYS`: Number of days to retain backups (default: 7)

### process_data.sh
Data processing pipeline script demonstrating:
- Data source and output configuration
- Multi-step processing workflow
- Processing statistics

**Environment Variables:**
- `DATA_SOURCE`: Input data location (default: /data/input)
- `OUTPUT_DIR`: Output directory (default: /data/output)

### cleanup.sh
Cleanup script for temporary files:
- Scans for old files
- Removes files older than specified age
- Reports space freed

**Environment Variables:**
- `TEMP_DIR`: Directory to clean (default: /tmp)
- `MAX_AGE_DAYS`: Maximum file age in days (default: 7)

### maintenance.sh
System maintenance script:
- Health checks
- Database optimization
- Cache clearing
- Log rotation

**Environment Variables:**
- `MAINTENANCE_MODE`: Type of maintenance to perform (default: standard)

### generate_report.sh
Report generation script:
- Gathers metrics
- Creates visualizations
- Prepares distribution

**Environment Variables:**
- `REPORT_TYPE`: Type of report to generate (default: weekly)
- `EMAIL_RECIPIENTS`: Recipients for report distribution (default: admin@example.com)

## Script Requirements

All scripts must:
1. Have execute permissions: `chmod +x script.sh`
2. Include a shebang: `#!/bin/bash`
3. Exit with proper exit codes (0 for success, non-zero for failure)
4. Log meaningful output to stdout

## Environment Variables

Scripts can access environment variables configured in `application.yml`:

```yaml
application:
  shellEnvironment:
    BACKUP_DIR: /tmp/backups
    RETENTION_DAYS: "7"
    DATA_SOURCE: /data/input
    OUTPUT_DIR: /data/output
    # ... more variables
```

Only variables listed in the job's `allowedEnvs` will be available to the script.

## Testing Scripts

### Run locally
```bash
cd scripts/samples
./hello_world.sh
```

### Run via CronManager
```bash
curl -X POST http://localhost:9010/execute/04-shell-basic/hello_world
```

### Pass parameters
```bash
curl -X POST http://localhost:9010/execute/04-shell-basic/manual_script \
  -d "params=my_parameter_value"
```

## Best Practices

1. **Always exit with proper codes**: Use `exit 0` for success, `exit 1` for errors
2. **Log meaningful output**: Use `echo` to provide status updates
3. **Handle errors gracefully**: Check command results and handle failures
4. **Use environment variables**: Don't hardcode paths or configuration
5. **Document your scripts**: Include comments explaining what the script does
6. **Test independently**: Always test scripts outside CronManager first

## Example Script Template

```bash
#!/bin/bash
# Script description

echo "========================================="
echo "Script Name Started"
echo "Timestamp: $(date)"
echo "========================================="
echo ""

# Use environment variables with defaults
MY_VAR=${MY_VAR:-default_value}

echo "--- Configuration ---"
echo "My Variable: $MY_VAR"
echo ""

# Main script logic
echo "Step 1: Doing something..."
echo "Step 2: Doing something else..."

# Error handling example
if [ $? -ne 0 ]; then
    echo "ERROR: Something failed"
    exit 1
fi

echo ""
echo "========================================="
echo "Script completed successfully!"
echo "========================================="
exit 0
```
