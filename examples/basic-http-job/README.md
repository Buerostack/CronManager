# Basic HTTP Job Example

This example demonstrates how to create a simple HTTP GET request job that runs on a schedule.

## What This Example Does

This job makes a GET request to a public API (JSONPlaceholder) every minute to verify the API is accessible.

## Files

- `health-check.yaml` - Job definition
- `README.md` - This file

## Job Definition

The job is defined in `health-check.yaml`:

```yaml
api_health_check:
  trigger: "0 * * * * ?"  # Every minute
  type: http
  method: GET
  url: https://jsonplaceholder.typicode.com/posts/1
```

## How to Run

### Option 1: Using Docker Compose (Recommended)

1. Copy the job definition to CronManager's DSL directory:
   ```bash
   cp health-check.yaml ../../DSL/samples/http/
   ```

2. Start CronManager:
   ```bash
   cd ../..
   docker-compose up -d
   ```

3. Verify the job is scheduled:
   ```bash
   curl http://localhost:9010/jobs
   ```

4. Watch the logs to see the job execute:
   ```bash
   docker-compose logs -f cronmanager
   ```

### Option 2: Manual Trigger

You can execute the job manually without waiting for the schedule:

```bash
# Trigger immediately
curl -X POST http://localhost:9010/execute/health-check/api_health_check

# Check execution history
curl http://localhost:9010/jobs
```

## Expected Output

When the job runs successfully, you'll see log output similar to:

```
INFO  e.b.c.m.HttpRequestJob - Executing HTTP job: api_health_check
INFO  e.b.c.s.HttpHelper - HTTP GET https://jsonplaceholder.typicode.com/posts/1
INFO  e.b.c.s.HttpHelper - Response status: 200
```

## Customization

### Change the Schedule

Modify the `trigger` field using Quartz cron format:
- `0 */5 * * * ?` - Every 5 minutes
- `0 0 * * * ?` - Every hour
- `0 0 9 * * ?` - Daily at 9 AM

### Change the URL

Replace the `url` field with your API endpoint:
```yaml
api_health_check:
  trigger: "0 */5 * * * ?"
  type: http
  method: GET
  url: https://api.yourservice.com/health
```

### Add Headers

Include custom headers:
```yaml
api_health_check:
  trigger: "0 */5 * * * ?"
  type: http
  method: GET
  url: https://api.yourservice.com/health
  headers:
    Authorization: Bearer YOUR_TOKEN
    Content-Type: application/json
```

## Troubleshooting

### Job Not Showing Up

Check that the YAML file is in the correct location and properly formatted:
```bash
docker exec cronmanager ls -la /app/DSL/samples/http/
```

### Job Failing

Check the logs for error details:
```bash
docker-compose logs -f cronmanager | grep api_health_check
```

Common issues:
- Invalid URL
- Network connectivity
- Firewall blocking outbound requests

## Next Steps

- Try [basic-shell-job](../basic-shell-job/) to learn about shell script execution
- See [advanced-scheduling](../advanced-scheduling/) for complex scheduling patterns
- Read the [HTTP Jobs How-To Guide](../../docs/how-to/create-http-job.md) for more details
