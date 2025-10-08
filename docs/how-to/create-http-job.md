# How to Create an HTTP Job

This guide shows you how to create and schedule HTTP request jobs in CronManager.

## Overview

HTTP jobs execute HTTP requests (GET, POST, PUT, DELETE, PATCH) on a schedule. Common use cases include:
- API health monitoring
- Webhook triggers
- Scheduled data synchronization
- External service notifications
- Automated API testing

## Basic HTTP GET Job

Create a YAML file in `DSL/samples/http/` directory:

**File: `DSL/samples/http/my-api-check.yaml`**

```yaml
api_status:
  trigger: "0 */10 * * * ?"  # Every 10 minutes
  type: http
  method: GET
  url: https://api.example.com/status
```

That's it! The job will execute every 10 minutes.

## Job Configuration Options

### Required Fields

- `trigger` - Quartz cron expression for scheduling
- `type` - Must be `http` for HTTP jobs
- `method` - HTTP method (GET, POST, PUT, DELETE, PATCH)
- `url` - Target URL

### Optional Fields

- `headers` - Custom HTTP headers
- `body` - Request body (for POST, PUT, PATCH)
- `startDate` - Job starts only after this date
- `endDate` - Job stops after this date

## HTTP Methods Examples

### GET Request

```yaml
get_users:
  trigger: "0 0 * * * ?"  # Every hour
  type: http
  method: GET
  url: https://api.example.com/users
```

### POST Request with Body

```yaml
create_record:
  trigger: "0 0 9 * * ?"  # Daily at 9 AM
  type: http
  method: POST
  url: https://api.example.com/records
  headers:
    Content-Type: application/json
    Authorization: Bearer YOUR_TOKEN
  body: |
    {
      "timestamp": "{{timestamp}}",
      "source": "cronmanager",
      "status": "active"
    }
```

### PUT Request

```yaml
update_status:
  trigger: "0 */30 * * * ?"  # Every 30 minutes
  type: http
  method: PUT
  url: https://api.example.com/status/daily-check
  headers:
    Content-Type: application/json
  body: |
    {
      "status": "checked",
      "timestamp": "{{timestamp}}"
    }
```

### DELETE Request

```yaml
cleanup_old_data:
  trigger: "0 0 3 * * ?"  # Daily at 3 AM
  type: http
  method: DELETE
  url: https://api.example.com/cleanup/old-records
  headers:
    Authorization: Bearer YOUR_TOKEN
```

### PATCH Request

```yaml
partial_update:
  trigger: "0 0 12 * * ?"  # Daily at noon
  type: http
  method: PATCH
  url: https://api.example.com/resources/123
  headers:
    Content-Type: application/json
  body: |
    {
      "lastChecked": "{{timestamp}}"
    }
```

## Adding Headers

### Single Header

```yaml
api_call_with_auth:
  trigger: "0 */5 * * * ?"
  type: http
  method: GET
  url: https://api.example.com/protected
  headers:
    Authorization: Bearer YOUR_API_TOKEN
```

### Multiple Headers

```yaml
api_call_multi_headers:
  trigger: "0 */5 * * * ?"
  type: http
  method: POST
  url: https://api.example.com/data
  headers:
    Authorization: Bearer YOUR_API_TOKEN
    Content-Type: application/json
    X-Custom-Header: custom-value
    User-Agent: CronManager/0.1.0
  body: |
    {
      "data": "example"
    }
```

## Time-Bounded Jobs

Run a job only during a specific time period:

```yaml
seasonal_job:
  trigger: "0 0 10 * * ?"  # Daily at 10 AM
  type: http
  method: POST
  url: https://api.example.com/promotions/send
  startDate: "2025-11-25T00:00:00"  # Black Friday
  endDate: "2025-11-28T23:59:59"    # Cyber Monday
  headers:
    Content-Type: application/json
  body: |
    {
      "campaign": "holiday-sale"
    }
```

## Testing Your Job

### 1. Add the Job Definition

```bash
# Copy your YAML file to the DSL directory
cp my-api-check.yaml DSL/samples/http/
```

### 2. Restart CronManager

```bash
docker-compose restart
```

Or reload without restart:

```bash
curl -X POST http://localhost:9010/reload/my-api-check
```

### 3. Verify Job is Scheduled

```bash
curl http://localhost:9010/jobs
```

### 4. Test Manually

Don't wait for the schedule - trigger immediately:

```bash
curl -X POST http://localhost:9010/execute/my-api-check/api_status
```

### 5. Check Logs

```bash
docker-compose logs -f cronmanager | grep api_status
```

## Schedule Patterns

### Common Schedules

```yaml
# Every minute
trigger: "0 * * * * ?"

# Every 5 minutes
trigger: "0 */5 * * * ?"

# Every hour at minute 0
trigger: "0 0 * * * ?"

# Every day at 2 AM
trigger: "0 0 2 * * ?"

# Every Monday at 9 AM
trigger: "0 0 9 ? * MON"

# Weekdays at 8 AM
trigger: "0 0 8 ? * MON-FRI"

# First day of month at midnight
trigger: "0 0 0 1 * ?"
```

See [advanced-scheduling example](../../examples/advanced-scheduling/) for more patterns.

## Best Practices

### 1. Use Meaningful Job Names

**Good**: `api_health_check`, `user_sync`, `daily_report`
**Bad**: `job1`, `test`, `temp`

### 2. Include Timeouts in API Design

HTTP jobs will wait for the response. Ensure your API has reasonable timeouts.

### 3. Handle Authentication Securely

Don't hardcode sensitive tokens in YAML files. Use environment variables or secrets management.

**Bad**:
```yaml
headers:
  Authorization: Bearer hardcoded_secret_token_12345
```

**Better**: Store in environment and reference in configuration (future enhancement)

### 4. Log Appropriately

CronManager logs HTTP requests and responses. Sensitive data will appear in logs.

### 5. Test Before Scheduling

Always test with `/execute` endpoint before relying on the schedule:

```bash
curl -X POST http://localhost:9010/execute/my-jobs/my_job
```

### 6. Monitor Execution

Check logs regularly for failures:

```bash
docker-compose logs -f cronmanager | grep ERROR
```

## Troubleshooting

### Job Not Appearing

**Check**: Job definition file location
```bash
docker exec cronmanager ls -la /app/DSL/samples/http/
```

**Check**: YAML syntax
```bash
# Use a YAML validator
yamllint my-api-check.yaml
```

### Job Not Executing

**Check**: Cron expression is valid
- Use [crontab.guru](https://crontab.guru/) (note: add seconds field for Quartz)
- Check logs for scheduling errors

**Check**: Time boundaries
- Verify `startDate` and `endDate` if used
- Check container timezone (set in docker-compose.yml)

### HTTP Request Failing

**Check logs**:
```bash
docker-compose logs cronmanager | grep -A 10 "job-name"
```

Common issues:
- Invalid URL
- Network connectivity from container
- API authentication failure
- API rate limiting

**Test manually**:
```bash
# From your machine
curl -v https://api.example.com/endpoint

# From container
docker exec cronmanager curl -v https://api.example.com/endpoint
```

### Response Errors

Check HTTP response codes in logs:
- `401` - Authentication failed
- `404` - Endpoint not found
- `429` - Rate limited
- `500` - API server error
- `503` - Service unavailable

## Advanced Patterns

### Webhook with Dynamic Data

```yaml
webhook_notification:
  trigger: "0 0 * * * ?"  # Hourly
  type: http
  method: POST
  url: https://hooks.example.com/notifications
  headers:
    Content-Type: application/json
  body: |
    {
      "event": "hourly_check",
      "timestamp": "{{timestamp}}",
      "source": "cronmanager"
    }
```

### Health Check with Alerting

Create a job that checks an API and triggers alerts on failure (the API itself handles alerting):

```yaml
critical_service_check:
  trigger: "0 */2 * * * ?"  # Every 2 minutes
  type: http
  method: GET
  url: https://monitoring.example.com/check/critical-service
```

### Scheduled Data Export

```yaml
export_daily_data:
  trigger: "0 0 1 * * ?"  # Daily at 1 AM
  type: http
  method: POST
  url: https://api.example.com/exports/trigger
  headers:
    Authorization: Bearer YOUR_TOKEN
    Content-Type: application/json
  body: |
    {
      "exportType": "daily",
      "format": "csv"
    }
```

## Next Steps

- Learn about [shell script jobs](create-shell-job.md)
- Explore [advanced scheduling patterns](../../examples/advanced-scheduling/)
- Review the [HTTP job samples](../../DSL/samples/http/)
- Check the [API reference](../reference/openapi.yaml)
