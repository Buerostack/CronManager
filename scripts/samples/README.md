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

## Usage

### Creating Jobs

To use these scripts in jobs, create a YAML file in `DSL/samples/shell/`:

```yaml
my_script_job:
  trigger: "0 0 * * * ?"  # Hourly
  type: exec
  command: ./scripts/samples/hello_world.sh
```

For complete guidance, see:
- **[Creating Shell Jobs](../../docs/how-to/create-shell-job.md)** - Complete shell job guide
- **[Shell Job Samples](../../DSL/samples/README.md)** - YAML configuration examples

### Testing Scripts

**Run locally:**
```bash
cd scripts/samples
./hello_world.sh
```

**Run via CronManager:**

See **[Getting Started Guide](../../docs/GETTING_STARTED.md#verify-installation)** for testing commands.

## Best Practices

1. **Always exit with proper codes**: Use `exit 0` for success, `exit 1` for errors
2. **Log meaningful output**: Use `echo` to provide status updates
3. **Handle errors gracefully**: Check command results and handle failures
4. **Use environment variables**: Don't hardcode paths or configuration
5. **Document your scripts**: Include comments explaining what the script does
6. **Test independently**: Always test scripts outside CronManager first

## Script Template

For a complete script template with best practices, see **[Shell Job Guide - Script Examples](../../docs/how-to/create-shell-job.md#script-examples)**.

## See Also

- **[Environment Variables](../../docs/how-to/create-shell-job.md#using-environment-variables)** - How to configure and use environment variables
- **[Troubleshooting](../../docs/TROUBLESHOOTING.md#script-execution-issues)** - Script execution issues
- **[Basic Shell Job Example](../../examples/basic-shell-job/)** - Runnable example
