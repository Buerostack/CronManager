-- Initialize TimescaleDB extension and create schema for CronManager

-- Enable TimescaleDB extension
CREATE EXTENSION IF NOT EXISTS timescaledb;

-- Create job execution history table
CREATE TABLE IF NOT EXISTS job_execution_history (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(255) NOT NULL,
    job_group VARCHAR(255),
    job_type VARCHAR(50),

    -- Execution details
    execution_time TIMESTAMP NOT NULL,
    duration_ms BIGINT,
    status VARCHAR(50),

    -- HTTP-specific fields
    http_method VARCHAR(10),
    http_url TEXT,
    http_status_code INTEGER,

    -- Retry tracking
    attempt_number INTEGER DEFAULT 1,
    max_attempts INTEGER,
    retry_reason TEXT,

    -- Result/error details
    response_body TEXT,
    error_message TEXT,
    stack_trace TEXT
);

-- Convert to TimescaleDB hypertable (partitioned by time)
SELECT create_hypertable('job_execution_history', 'execution_time', if_not_exists => TRUE);

-- Create indexes for fast queries
CREATE INDEX IF NOT EXISTS idx_job_name ON job_execution_history(job_name);
CREATE INDEX IF NOT EXISTS idx_execution_time ON job_execution_history(execution_time DESC);
CREATE INDEX IF NOT EXISTS idx_status ON job_execution_history(status);
CREATE INDEX IF NOT EXISTS idx_job_name_time ON job_execution_history(job_name, execution_time DESC);

-- Add data retention policy: Keep data for 90 days
SELECT add_retention_policy('job_execution_history', INTERVAL '90 days', if_not_exists => TRUE);

-- Create continuous aggregate for hourly statistics
CREATE MATERIALIZED VIEW IF NOT EXISTS job_execution_hourly_stats
WITH (timescaledb.continuous) AS
SELECT
    time_bucket('1 hour', execution_time) AS hour,
    job_name,
    job_type,
    COUNT(*) AS total_executions,
    COUNT(*) FILTER (WHERE status = 'SUCCESS') AS successful_executions,
    COUNT(*) FILTER (WHERE status = 'FAILED') AS failed_executions,
    COUNT(*) FILTER (WHERE status = 'RETRYING') AS retrying_executions,
    AVG(duration_ms) AS avg_duration_ms,
    MAX(duration_ms) AS max_duration_ms,
    MIN(duration_ms) AS min_duration_ms,
    AVG(attempt_number) AS avg_attempts
FROM job_execution_history
GROUP BY hour, job_name, job_type;

-- Add refresh policy for continuous aggregate (update every hour)
SELECT add_continuous_aggregate_policy('job_execution_hourly_stats',
    start_offset => INTERVAL '3 hours',
    end_offset => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour',
    if_not_exists => TRUE);

-- Create continuous aggregate for daily statistics
CREATE MATERIALIZED VIEW IF NOT EXISTS job_execution_daily_stats
WITH (timescaledb.continuous) AS
SELECT
    time_bucket('1 day', execution_time) AS day,
    job_name,
    job_type,
    COUNT(*) AS total_executions,
    COUNT(*) FILTER (WHERE status = 'SUCCESS') AS successful_executions,
    COUNT(*) FILTER (WHERE status = 'FAILED') AS failed_executions,
    AVG(duration_ms) AS avg_duration_ms,
    PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY duration_ms) AS median_duration_ms,
    PERCENTILE_CONT(0.95) WITHIN GROUP (ORDER BY duration_ms) AS p95_duration_ms,
    PERCENTILE_CONT(0.99) WITHIN GROUP (ORDER BY duration_ms) AS p99_duration_ms
FROM job_execution_history
GROUP BY day, job_name, job_type;

-- Add refresh policy for daily aggregate
SELECT add_continuous_aggregate_policy('job_execution_daily_stats',
    start_offset => INTERVAL '7 days',
    end_offset => INTERVAL '1 day',
    schedule_interval => INTERVAL '1 day',
    if_not_exists => TRUE);

-- Grant permissions
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO cronmanager;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO cronmanager;
