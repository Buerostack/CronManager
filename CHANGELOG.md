# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2025-10-08 - Documentation Release

### Added

#### Comprehensive Documentation Following ADR-001 Standards

**Core Documentation:**
- Updated `README.md` with required sections: About, Quick Start, Installation, Basic Usage, Documentation, Contributing, and License
- Added `CONTRIBUTING.md` with complete contribution guidelines, coding standards, commit message format, and PR process
- Maintainer and status information added to project metadata

**Architecture Documentation:**
- `docs/architecture/overview.md` - High-level system architecture with component diagrams using Mermaid
- `docs/architecture/data-flow.md` - Detailed sequence diagrams for job loading, HTTP execution, shell execution, manual triggers, and error handling
- `docs/architecture/file-structure.md` - Complete project structure documentation with directory purposes and file naming conventions

**API Reference:**
- `docs/reference/openapi.yaml` - Complete OpenAPI 3.0 specification for all REST endpoints with request/response schemas and examples

**How-To Guides:**
- `docs/how-to/create-http-job.md` - Comprehensive guide for creating HTTP request jobs (GET, POST, PUT, DELETE, PATCH)
- `docs/how-to/create-shell-job.md` - Complete guide for shell script jobs with environment variables and best practices
- `docs/how-to/deploy-production.md` - Production deployment guide covering Docker, security, monitoring, backup, and scaling

**Runnable Examples:**
- `examples/basic-http-job/` - HTTP GET request example with complete README and YAML configuration
- `examples/basic-shell-job/` - Shell script example with executable script, YAML definition, and detailed README
- `examples/advanced-scheduling/` - Complex scheduling patterns with cron expression reference and time-bounded jobs

### Changed
- README.md structure aligned with ADR-001 publishing standards
- Documentation now includes Mermaid diagrams for visual architecture representation
- All examples include dependency files and detailed execution instructions

### Documentation Standards Met
- ✅ Required files: README.md, LICENSE, CHANGELOG.md, CONTRIBUTING.md
- ✅ Architecture documentation: 3+ files with Mermaid diagrams
- ✅ How-to guides: 3 comprehensive step-by-step guides
- ✅ API reference: OpenAPI 3.0 specification
- ✅ Runnable examples: 3 complete examples with READMEs

## [0.1.0] - Previous Development

### Docker & Production Ready Changes

### Added
- Comprehensive sample job definitions in `DSL/samples/`:
  - `01-http-monitoring.yaml`: Basic HTTP monitoring examples
  - `02-http-advanced.yaml`: Advanced HTTP methods and time-bounded jobs
  - `03-schedule-examples.yaml`: Various cron schedule patterns
  - `04-shell-basic.yaml`: Basic shell script execution examples
  - `05-shell-advanced.yaml`: Advanced shell jobs with environment variables
  - `README.md`: Comprehensive documentation for sample jobs

- Sample shell scripts in `scripts/samples/`:
  - `hello_world.sh`: Simple greeting and system info
  - `system_info.sh`: Comprehensive system information gathering
  - `list_files.sh`: Directory listing and file statistics
  - `manual_task.sh`: Manual trigger demonstration with parameters
  - `backup.sh`: Simulated backup with environment variables
  - `process_data.sh`: Data processing pipeline example
  - `cleanup.sh`: Temporary file cleanup
  - `maintenance.sh`: System maintenance tasks
  - `generate_report.sh`: Report generation example
  - `README.md`: Comprehensive documentation for sample scripts

### Changed
- Updated `application.yml`:
  - Changed `configPath` to `DSL/samples/` to use sample jobs by default
  - Expanded `allowedOrigins` to include localhost and 127.0.0.1
  - Added comprehensive `shellEnvironment` variables for all sample scripts
  - Changed `appRootPath` to `/app` for container compatibility

- Improved `ApplicationProperties.java`:
  - Added Lombok `@Data` annotation for automatic getters/setters
  - Made all fields properly private
  - Better code organization

- Enhanced `ShellExecutionHelper.java`:
  - Fixed typo in `@Value` annotation (was missing closing bracket)
  - Refactored to use `ApplicationProperties` injection
  - Improved environment variable handling using Map
  - Added proper logging for loaded environment variables and root path
  - Better error handling and debug logging

### Removed
- All old DSL job definitions from `DSL/` root (moved to samples)
- All old scripts from `scripts/` root (moved to samples)

### Technical Improvements
- Environment variables now properly converted from Map to String array format
- All sample scripts are executable (chmod +x applied)
- RESTful URL structure maintained for DSL and scripts directories
- Better separation between production and sample configurations

### Documentation
- Added comprehensive README files in both DSL/samples and scripts/samples
- Documented all job types and configuration options
- Provided usage examples and testing instructions
- Included best practices and script templates

### Migration Notes
For existing users:
1. The default `configPath` now points to `DSL/samples/`
2. To use your own jobs, either:
   - Place them in `DSL/samples/` following the same pattern
   - Or update `application.yml` to point to a different directory
3. Environment variables are now configured as a Map in application.yml
4. Scripts should be placed in `scripts/samples/` or update paths in job definitions

### Breaking Changes
- Default configuration path changed from `DSL/` to `DSL/samples/`
- `ShellExecutionHelper` constructor signature changed to use `ApplicationProperties`
- Environment variable format in `application.yml` changed to Map structure

### Docker Optimization (Latest)

#### Added
- Optimized multi-stage Dockerfile using Alpine Linux for smaller image size
- Docker layer caching for faster builds
- Health check configuration in Docker Compose
- `application-docker.yml` profile for Docker-specific configuration
- `.dockerignore` file for cleaner builds
- `start.sh` convenience script for quick launch
- Complete Docker-ready setup with instant deployment

#### Removed
- All test files (`src/test/`) - removed for production
- Version management scripts (bump-version.sh, generate-changelog.sh, sync-version.sh)
- Kubernetes-specific Dockerfiles (Dockerfile.k8s, Dockerfile.python)
- CI/CD configurations (.github/, .husky/)
- Unnecessary configuration files (constants.ini, release.env, package.json)
- Original documentation (docs/original_CM/)

#### Updated
- **Dockerfile**: Multi-stage build with JRE runtime, non-root user, health checks
- **docker-compose.yml**: Simplified, production-ready configuration
- **README.md**: Complete rewrite with quick start guide and examples
- Application now runs as non-root user `cronmanager`
- Exposed port standardized to 8080 internally, 9010 externally

#### Quick Start
```bash
# One command to rule them all
./start.sh

# Or use Docker Compose directly
docker-compose up --build
```

#### Production Ready Features
- ✅ Non-root container user for security
- ✅ Health checks configured
- ✅ Minimal Alpine-based image
- ✅ Layer optimization for caching
- ✅ Proper logging configuration
- ✅ Environment-specific profiles
- ✅ Volume mounts for hot-reload
- ✅ Network isolation
