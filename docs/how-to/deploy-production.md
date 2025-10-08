# Production Deployment Guide

This guide covers deploying CronManager in production environments.

## Prerequisites

- Docker and Docker Compose installed
- PostgreSQL database (or use included Docker Compose setup)
- Basic understanding of Docker networking
- Access to deployment server

## Quick Production Start

### Option 1: Docker Compose (Recommended)

The included `docker-compose.yml` is production-ready:

```bash
# Clone the repository
git clone https://github.com/buerostack/CronManager.git
cd CronManager

# Start in detached mode
docker-compose up -d

# Check status
docker-compose ps
```

### Option 2: Standalone Docker

Build and run without Docker Compose:

```bash
# Build the image
docker build -t cronmanager:latest .

# Run the container
docker run -d \
  --name cronmanager \
  -p 9010:8080 \
  -v $(pwd)/DSL/samples:/app/DSL \
  -v $(pwd)/scripts/samples:/app/scripts \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e TZ=Europe/Tallinn \
  cronmanager:latest
```

## Production Configuration

### Environment Variables

Set these in `docker-compose.yml` or pass via `-e` flag:

```yaml
environment:
  # Spring profile
  - SPRING_PROFILES_ACTIVE=docker

  # Timezone
  - TZ=Europe/Tallinn

  # Database (if not using included PostgreSQL)
  - SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/cronmanager
  - SPRING_DATASOURCE_USERNAME=cronmanager
  - SPRING_DATASOURCE_PASSWORD=your-secure-password

  # JVM options
  - JAVA_OPTS=-Xms256m -Xmx512m
```

### Database Configuration

#### Using Included PostgreSQL

The `docker-compose.yml` includes a PostgreSQL service:

```yaml
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: cronmanager
      POSTGRES_USER: cronmanager
      POSTGRES_PASSWORD: cronmanager_password  # Change this!
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ./db/init-db.sql:/docker-entrypoint-initdb.d/init.sql
```

**Important**: Change the default password before deploying to production.

#### Using External PostgreSQL

Edit `application-docker.yml` or set environment variables:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-db-host:5432/cronmanager
    username: cronmanager
    password: ${DB_PASSWORD}  # Use environment variable
    driver-class-name: org.postgresql.Driver
```

Start with external database:

```bash
docker run -d \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://db.example.com:5432/cronmanager \
  -e SPRING_DATASOURCE_USERNAME=cronmanager \
  -e SPRING_DATASOURCE_PASSWORD=${DB_PASSWORD} \
  cronmanager:latest
```

### Security Hardening

#### 1. Change Default Passwords

Replace all default passwords in:
- `docker-compose.yml` (PostgreSQL)
- Environment variables
- Configuration files

#### 2. Use Secrets Management

For Kubernetes/Swarm:

```yaml
# kubernetes secret
apiVersion: v1
kind: Secret
metadata:
  name: cronmanager-secrets
type: Opaque
data:
  db-password: <base64-encoded-password>
```

#### 3. Restrict CORS

Edit `application.yml`:

```yaml
cors:
  allowedOrigins:
    - "https://your-frontend.com"  # Specific origins only
  # Don't use "*" in production
```

#### 4. Enable HTTPS

Use a reverse proxy (nginx, Traefik, etc.):

**nginx example**:
```nginx
server {
    listen 443 ssl;
    server_name cronmanager.example.com;

    ssl_certificate /etc/ssl/certs/cronmanager.crt;
    ssl_certificate_key /etc/ssl/private/cronmanager.key;

    location / {
        proxy_pass http://localhost:9010;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 5. Limit API Access

Use firewall rules or network policies:

```bash
# Allow only from specific IPs
iptables -A INPUT -p tcp --dport 9010 -s 10.0.0.0/8 -j ACCEPT
iptables -A INPUT -p tcp --dport 9010 -j DROP
```

### Resource Limits

Set resource limits in `docker-compose.yml`:

```yaml
services:
  cronmanager:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

Or with `docker run`:

```bash
docker run -d \
  --cpus="1.0" \
  --memory="1g" \
  cronmanager:latest
```

### Health Checks

Health check is configured in `docker-compose.yml`:

```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 3
  start_period: 40s
```

Monitor health:

```bash
# Check health status
docker inspect --format='{{.State.Health.Status}}' cronmanager

# View health logs
docker inspect --format='{{json .State.Health}}' cronmanager | jq
```

## Networking

### Port Mapping

Default ports:
- Internal: `8080` (inside container)
- External: `9010` (exposed to host)

Change external port:

```yaml
ports:
  - "8888:8080"  # Access via port 8888
```

### Docker Networks

For multi-container setups:

```yaml
networks:
  app-network:
    driver: bridge

services:
  cronmanager:
    networks:
      - app-network

  postgres:
    networks:
      - app-network
```

## Persistence

### Job Definitions

Mount your job definitions:

```yaml
volumes:
  - /path/to/your/jobs:/app/DSL:ro  # Read-only
```

### Scripts

Mount your scripts:

```yaml
volumes:
  - /path/to/your/scripts:/app/scripts:ro  # Read-only
```

### Database

Persist PostgreSQL data:

```yaml
volumes:
  - postgres-data:/var/lib/postgresql/data

volumes:
  postgres-data:
    driver: local
```

Or use external volume:

```bash
docker volume create --name cronmanager-db-data
```

## Monitoring

### Application Logs

View logs:

```bash
# All logs
docker-compose logs cronmanager

# Follow logs
docker-compose logs -f cronmanager

# Last 100 lines
docker-compose logs --tail=100 cronmanager

# Logs since timestamp
docker-compose logs --since 2025-10-08T10:00:00 cronmanager
```

### Log Aggregation

Send logs to external system:

**Fluentd example**:
```yaml
services:
  cronmanager:
    logging:
      driver: fluentd
      options:
        fluentd-address: localhost:24224
        tag: cronmanager
```

**Syslog example**:
```yaml
logging:
  driver: syslog
  options:
    syslog-address: "tcp://syslog.example.com:514"
```

### Metrics

Spring Boot Actuator endpoints:

```bash
# Health
curl http://localhost:9010/actuator/health

# Metrics
curl http://localhost:9010/actuator/metrics

# Info
curl http://localhost:9010/actuator/info
```

Configure Prometheus scraping:

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'cronmanager'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['cronmanager:8080']
```

## Backup and Recovery

### Backup Strategy

#### 1. Database Backup

```bash
# Backup PostgreSQL
docker exec postgres pg_dump -U cronmanager cronmanager > backup.sql

# Automated daily backup
0 2 * * * docker exec postgres pg_dump -U cronmanager cronmanager > /backups/cronmanager-$(date +\%Y\%m\%d).sql
```

#### 2. Configuration Backup

```bash
# Backup job definitions and scripts
tar -czf cronmanager-config-$(date +%Y%m%d).tar.gz \
  DSL/ scripts/ src/main/resources/application*.yml
```

### Recovery

#### Restore Database

```bash
# Stop the application
docker-compose stop cronmanager

# Restore database
docker exec -i postgres psql -U cronmanager cronmanager < backup.sql

# Restart application
docker-compose start cronmanager
```

#### Restore Configuration

```bash
# Extract backup
tar -xzf cronmanager-config-20251008.tar.gz

# Restart to load new configuration
docker-compose restart cronmanager
```

## Updates and Maintenance

### Updating CronManager

```bash
# Pull latest changes
git pull origin main

# Rebuild and restart
docker-compose up -d --build

# Check logs for issues
docker-compose logs -f cronmanager
```

### Database Migrations

Liquibase runs automatically on startup. To verify:

```bash
# Check migration status in logs
docker-compose logs cronmanager | grep liquibase
```

### Zero-Downtime Updates

For critical systems:

1. Run multiple instances behind a load balancer
2. Update one instance at a time
3. Verify health before updating next instance

## Scaling

### Horizontal Scaling

Run multiple instances:

```yaml
services:
  cronmanager:
    deploy:
      replicas: 3
```

**Important**: Quartz scheduler clustering is not yet implemented. Multiple instances will execute jobs independently, potentially causing duplicates.

### Vertical Scaling

Increase resources:

```yaml
environment:
  - JAVA_OPTS=-Xms512m -Xmx2g
deploy:
  resources:
    limits:
      memory: 2.5G
```

## Troubleshooting

### Container Won't Start

Check logs:
```bash
docker-compose logs cronmanager
```

Common issues:
- Database connection failed
- Port already in use
- Invalid configuration

### Jobs Not Loading

```bash
# Check DSL directory
docker exec cronmanager ls -la /app/DSL/samples/

# Check for YAML errors
docker-compose logs cronmanager | grep "Error reading"
```

### Performance Issues

Monitor resources:
```bash
# Resource usage
docker stats cronmanager

# Thread dump
docker exec cronmanager jstack 1 > thread-dump.txt
```

## Production Checklist

Before deploying to production:

- [ ] Changed all default passwords
- [ ] Configured proper database
- [ ] Set correct timezone
- [ ] Enabled health checks
- [ ] Configured resource limits
- [ ] Set up monitoring and logging
- [ ] Configured backups
- [ ] Tested job execution
- [ ] Reviewed security settings
- [ ] Documented custom configurations
- [ ] Set up alerting for failures
- [ ] Tested recovery procedures

## Support

For production issues:
- Check [troubleshooting section](../../README.md#troubleshooting)
- Review [architecture documentation](../architecture/overview.md)
- Open an issue on [GitHub](https://github.com/buerostack/CronManager/issues)
