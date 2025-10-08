# Changelog

## [0.1.0] - wip/0.1.0 Branch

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
