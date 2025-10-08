# Build stage
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace/app

# Copy Gradle wrapper and dependencies
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Download dependencies (cached layer)
RUN ./gradlew dependencies --no-daemon || true

# Copy source code
COPY src src

# Build application
RUN ./gradlew clean bootJar -x test --no-daemon

# Extract JAR layers for better caching
RUN mkdir -p build/extracted && \
    java -Djarmode=layertools -jar build/libs/*.jar extract --destination build/extracted

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="Buerostack CronManager"
LABEL description="CronManager - Cron-based job scheduler for Buerostack"

# Install bash for shell scripts
RUN apk add --no-cache bash curl

# Create app directory
WORKDIR /app

# Copy application layers from build stage
COPY --from=build /workspace/app/build/extracted/dependencies/ ./
COPY --from=build /workspace/app/build/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/app/build/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/app/build/extracted/application/ ./

# Copy DSL and scripts
COPY DSL /app/DSL
COPY scripts /app/scripts

# Make scripts executable
RUN chmod +x /app/scripts/samples/*.sh 2>/dev/null || true

# Create non-root user
RUN addgroup -S cronmanager && \
    adduser -S cronmanager -G cronmanager && \
    chown -R cronmanager:cronmanager /app

# Switch to non-root user
USER cronmanager

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
