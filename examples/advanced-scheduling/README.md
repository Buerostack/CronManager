# Advanced Scheduling Example

This example demonstrates advanced scheduling patterns including time-bounded jobs, multiple schedules, and complex cron expressions.

## What This Example Does

Shows three different scheduling patterns:
1. **Business Hours Job** - Only runs during weekday business hours
2. **Time-Bounded Job** - Runs for a specific period (seasonal job)
3. **Multiple Frequency Job** - Different schedules for different times

## Files

- `advanced-schedules.yaml` - Job definitions with complex schedules
- `README.md` - This file

## Schedule Patterns

### 1. Business Hours Only

Runs every hour, but only Monday-Friday, 9 AM to 5 PM:

```yaml
business_hours_check:
  trigger: "0 0 9-17 ? * MON-FRI"  # Weekdays 9 AM - 5 PM
  type: http
  method: GET
  url: https://jsonplaceholder.typicode.com/users
```

**Cron breakdown:**
- `0` - At second 0
- `0` - At minute 0
- `9-17` - Hours 9 through 17 (9 AM - 5 PM)
- `?` - Any day of month
- `*` - Every month
- `MON-FRI` - Monday through Friday

### 2. Time-Bounded Job

Runs during a specific date range (e.g., holiday season):

```yaml
seasonal_job:
  trigger: "0 0 12 * * ?"  # Daily at noon
  type: http
  method: GET
  url: https://jsonplaceholder.typicode.com/posts
  startDate: "2025-12-01T00:00:00"
  endDate: "2025-12-31T23:59:59"
```

This job only executes between December 1-31, 2025.

### 3. Complex Schedule Pattern

Runs at multiple specific times during the day:

```yaml
multi_frequency_job:
  trigger: "0 0 6,12,18 * * ?"  # At 6 AM, 12 PM, and 6 PM
  type: http
  method: GET
  url: https://jsonplaceholder.typicode.com/todos/1
```

## How to Run

### Step 1: Copy Job Definition

```bash
cp advanced-schedules.yaml ../../DSL/samples/
```

### Step 2: Start CronManager

```bash
cd ../..
docker-compose up -d
```

### Step 3: Verify Schedules

```bash
# List all jobs with their schedules
curl http://localhost:9010/jobs | jq
```

### Step 4: Test Manually

Since these jobs have specific time requirements, test them manually:

```bash
# Test business hours job
curl -X POST http://localhost:9010/execute/advanced-schedules/business_hours_check

# Test seasonal job
curl -X POST http://localhost:9010/execute/advanced-schedules/seasonal_job

# Test multi-frequency job
curl -X POST http://localhost:9010/execute/advanced-schedules/multi_frequency_job
```

## More Cron Expression Examples

### Frequency-Based

```yaml
# Every 30 seconds
trigger: "*/30 * * * * ?"

# Every 15 minutes
trigger: "0 */15 * * * ?"

# Every 2 hours
trigger: "0 0 */2 * * ?"

# Every 6 hours starting at midnight
trigger: "0 0 0/6 * * ?"
```

### Time-Specific

```yaml
# Daily at 3 AM
trigger: "0 0 3 * * ?"

# Weekly on Sunday at 2 AM
trigger: "0 0 2 ? * SUN"

# First day of month at midnight
trigger: "0 0 0 1 * ?"

# Last day of month at 11:59 PM
trigger: "0 59 23 L * ?"
```

### Day-Specific

```yaml
# Weekdays only at 9 AM
trigger: "0 0 9 ? * MON-FRI"

# Weekends only at 10 AM
trigger: "0 0 10 ? * SAT,SUN"

# Every Monday and Thursday at 8 AM
trigger: "0 0 8 ? * MON,THU"

# First Monday of month at 9 AM
trigger: "0 0 9 ? * MON#1"
```

### Complex Patterns

```yaml
# Every 10 minutes during business hours on weekdays
trigger: "0 */10 9-17 ? * MON-FRI"

# Every 5 minutes, but only on the 1st and 15th of month
trigger: "0 */5 * 1,15 * ?"

# At 8:00, 8:30, 16:00, and 16:30 on weekdays
trigger: "0 0,30 8,16 ? * MON-FRI"
```

## Quartz Cron Format Reference

Format: `second minute hour day-of-month month day-of-week`

### Special Characters

- `*` - All values (every)
- `?` - No specific value (use for day-of-month or day-of-week)
- `-` - Range (e.g., `10-12` = 10, 11, 12)
- `,` - List (e.g., `MON,WED,FRI`)
- `/` - Increments (e.g., `*/5` = every 5)
- `L` - Last (e.g., `L` in day-of-month = last day of month)
- `W` - Weekday (e.g., `15W` = nearest weekday to the 15th)
- `#` - Nth occurrence (e.g., `FRI#3` = third Friday)

### Field Values

- **Second**: 0-59
- **Minute**: 0-59
- **Hour**: 0-23
- **Day of Month**: 1-31 (use `?` if specifying day-of-week)
- **Month**: 1-12 or JAN-DEC
- **Day of Week**: 1-7 or SUN-SAT (use `?` if specifying day-of-month)

## Time Boundaries

Use `startDate` and `endDate` for time-bounded jobs:

```yaml
holiday_promotion:
  trigger: "0 0 10 * * ?"  # Daily at 10 AM
  type: http
  method: POST
  url: https://api.example.com/promotions/send
  startDate: "2025-11-25T00:00:00"  # Black Friday
  endDate: "2025-11-28T23:59:59"    # Cyber Monday
```

**Format**: ISO 8601 datetime string (YYYY-MM-DDTHH:mm:ss)

## Testing Your Schedules

### Online Cron Expression Tester
Use tools like [crontab.guru](https://crontab.guru/) or [CronMaker](http://www.cronmaker.com/) to validate expressions.

**Note**: These tools use Unix cron format (5 fields), while Quartz uses 6 fields (includes seconds).

### Check Next Execution

Unfortunately, CronManager doesn't currently expose next execution time via API. To verify your schedule is correct:

1. Set a test schedule that should trigger soon (e.g., next minute)
2. Watch the logs for execution
3. Verify timing matches expectations

```bash
# Watch for job execution
docker-compose logs -f cronmanager | grep "Executing"
```

## Common Pitfalls

### 1. Day-of-Month vs Day-of-Week Conflict

**Wrong**: `0 0 12 15 * MON`

This creates a conflict. Use `?` for one:

**Correct**: `0 0 12 15 * ?` (runs on 15th of month)
**Correct**: `0 0 12 ? * MON` (runs on Mondays)

### 2. Forgetting the Seconds Field

**Wrong** (Unix cron): `0 9 * * *`
**Correct** (Quartz): `0 0 9 * * ?`

### 3. Time Zone Issues

CronManager uses the container's time zone (set via `TZ` environment variable in docker-compose.yml). Default is `Europe/Tallinn`.

To change:
```yaml
# docker-compose.yml
environment:
  - TZ=America/New_York
```

## Next Steps

- Read the [Quartz CronTrigger Tutorial](http://www.quartz-scheduler.org/documentation/quartz-2.3.0/tutorials/crontrigger.html)
- See [DSL/samples/schedules/examples.yaml](../../DSL/samples/schedules/examples.yaml) for more patterns
- Try combining with shell scripts from [basic-shell-job](../basic-shell-job/)
