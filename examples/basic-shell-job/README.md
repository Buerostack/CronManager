# Basic Shell Job Example

This example demonstrates how to create a simple shell script job that runs on a schedule.

## What This Example Does

This job executes a bash script every 5 minutes that:
- Prints a greeting message
- Shows the current date and time
- Displays system uptime

## Files

- `hello-job.yaml` - Job definition
- `hello.sh` - Shell script to execute
- `README.md` - This file

## Script Content

The script (`hello.sh`) contains:

```bash
#!/bin/bash
echo "Hello from CronManager!"
echo "Current time: $(date)"
echo "System uptime: $(uptime)"
exit 0
```

## Job Definition

The job is defined in `hello-job.yaml`:

```yaml
hello_world:
  trigger: "0 */5 * * * ?"  # Every 5 minutes
  type: exec
  command: ./scripts/hello.sh
```

## How to Run

### Step 1: Make the Script Executable

```bash
chmod +x hello.sh
```

### Step 2: Copy Files to CronManager

```bash
# Copy the script
cp hello.sh ../../scripts/samples/

# Copy the job definition
cp hello-job.yaml ../../DSL/samples/shell/
```

### Step 3: Start CronManager

```bash
cd ../..
docker-compose up -d
```

### Step 4: Verify and Monitor

```bash
# Check the job is scheduled
curl http://localhost:9010/jobs

# Watch the logs
docker-compose logs -f cronmanager | grep hello_world

# Trigger manually (don't wait 5 minutes)
curl -X POST http://localhost:9010/execute/hello-job/hello_world
```

## Expected Output

When the job runs, you'll see output similar to:

```
INFO  e.b.c.m.ShellExecuteJob - Executing shell job: hello_world
INFO  e.b.c.s.ShellExecutionHelper - Executing command: ./scripts/hello.sh
Hello from CronManager!
Current time: Wed Oct  8 10:15:23 UTC 2025
System uptime: 10:15:23 up 5 days, 12:34, 0 users, load average: 0.15, 0.20, 0.18
INFO  e.b.c.s.ShellExecutionHelper - Command completed with exit code: 0
```

## Customization

### Change the Schedule

Modify the `trigger` field:
- `0 */10 * * * ?` - Every 10 minutes
- `0 0 * * * ?` - Every hour
- `0 30 9 * * ?` - Daily at 9:30 AM

### Use Environment Variables

Update the job definition to pass environment variables:

```yaml
hello_world:
  trigger: "0 */5 * * * ?"
  type: exec
  command: ./scripts/hello.sh
  allowedEnvs:
    - USERNAME
    - ENVIRONMENT
```

Update `application.yml` to define the variables:

```yaml
shell:
  environment:
    USERNAME: "cronuser"
    ENVIRONMENT: "production"
```

Access in the script:
```bash
#!/bin/bash
echo "Hello, $USERNAME!"
echo "Running in $ENVIRONMENT environment"
```

### Add Script Arguments

Modify the script to accept arguments:

```bash
#!/bin/bash
MESSAGE=${1:-"Hello from CronManager!"}
echo "$MESSAGE"
echo "Current time: $(date)"
exit 0
```

Update the job definition:
```yaml
hello_world:
  trigger: "0 */5 * * * ?"
  type: exec
  command: ./scripts/hello.sh "Custom greeting!"
```

## Troubleshooting

### Script Not Found

Verify the script location inside the container:
```bash
docker exec cronmanager ls -la /app/scripts/samples/
```

### Permission Denied

Make sure the script is executable:
```bash
chmod +x hello.sh
# Rebuild the container
docker-compose up -d --build
```

### Script Failing

Check exit code and error output in logs:
```bash
docker-compose logs cronmanager | grep -A 10 hello_world
```

Common issues:
- Script not executable
- Incorrect shebang (`#!/bin/bash`)
- Missing dependencies in container
- Environment variables not whitelisted

## Best Practices

1. **Always exit with a code**: Use `exit 0` for success, `exit 1` for errors
2. **Handle errors**: Check command results and provide meaningful error messages
3. **Log output**: Use `echo` to provide execution feedback
4. **Keep scripts simple**: Complex logic should be in application code, not shell scripts
5. **Test locally first**: Run scripts manually before scheduling

## Next Steps

- Try [advanced-scheduling](../advanced-scheduling/) for complex scheduling patterns
- Read the [Shell Jobs How-To Guide](../../docs/how-to/create-shell-job.md) for more details
- See [DSL/samples/shell/](../../DSL/samples/shell/) for more script examples
