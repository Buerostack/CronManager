# Contributing to CronManager

Thank you for your interest in contributing to CronManager! This document provides guidelines and instructions for contributing to the project.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [How to Contribute](#how-to-contribute)
- [Coding Standards](#coding-standards)
- [Testing Guidelines](#testing-guidelines)
- [Commit Message Guidelines](#commit-message-guidelines)
- [Pull Request Process](#pull-request-process)
- [Documentation](#documentation)

## Code of Conduct

This project is part of the Buerostack initiative. We are committed to providing a welcoming and inclusive environment for all contributors. Please:

- Be respectful and considerate
- Welcome newcomers and help them get started
- Focus on constructive feedback
- Assume good intentions
- Respect differing viewpoints and experiences

## Getting Started

1. **Fork the repository** on GitHub
2. **Clone your fork** locally:
   ```bash
   git clone https://github.com/YOUR_USERNAME/CronManager.git
   cd CronManager
   ```
3. **Add the upstream repository**:
   ```bash
   git remote add upstream https://github.com/buerostack/CronManager.git
   ```
4. **Create a branch** for your changes:
   ```bash
   git checkout -b feature/your-feature-name
   ```

## Development Setup

### Prerequisites

- Java 17 or higher
- Docker and Docker Compose (for containerized testing)
- Git
- A code editor (IntelliJ IDEA, VS Code, etc.)

### Local Development

```bash
# Build the project
./gradlew build

# Run locally
./gradlew bootRun

# Run with Docker
docker-compose up --build
```

### Project Structure

Familiarize yourself with the project structure:
- `src/main/java/` - Java source code
- `src/main/resources/` - Configuration files
- `DSL/samples/` - Sample job definitions
- `scripts/samples/` - Sample shell scripts
- `docs/` - Documentation
- `examples/` - Runnable examples

See [docs/architecture/file-structure.md](docs/architecture/file-structure.md) for details.

## How to Contribute

### Reporting Bugs

If you find a bug:

1. **Check existing issues** to avoid duplicates
2. **Create a new issue** with:
   - Clear, descriptive title
   - Steps to reproduce
   - Expected vs actual behavior
   - Environment details (OS, Java version, Docker version)
   - Log output if applicable

### Suggesting Features

Feature suggestions are welcome! Please:

1. **Check existing issues and discussions** first
2. **Create a feature request issue** with:
   - Clear use case description
   - Why this feature would be valuable
   - Proposed implementation (if you have ideas)
   - Any potential drawbacks or concerns

### Contributing Code

We welcome code contributions for:
- Bug fixes
- New features
- Performance improvements
- Documentation improvements
- Test coverage
- Code refactoring

## Coding Standards

### Java Code Style

- Follow standard Java naming conventions
- Use meaningful variable and method names
- Keep methods focused and concise
- Add JavaDoc comments for public APIs
- Use Lombok annotations where appropriate (@Data, @Slf4j, etc.)

```java
// Good
@Slf4j
@Service
public class CronService {
    /**
     * Executes a job manually by its key.
     * @param fileName The YAML file containing the job
     * @param jobName The name of the job to execute
     * @throws JobExecutionException if the job cannot be executed
     */
    public void executeJob(String fileName, String jobName) throws JobExecutionException {
        log.info("Executing job: {}/{}", fileName, jobName);
        // Implementation
    }
}
```

### YAML Style

- Use 2-space indentation
- Use lowercase with underscores for job names
- Include comments for complex configurations

```yaml
# Good
my_scheduled_job:
  trigger: "0 */5 * * * ?"  # Every 5 minutes
  type: http
  method: GET
  url: https://api.example.com/endpoint
```

### Shell Script Style

- Use `#!/bin/bash` shebang
- Add descriptive comments
- Always exit with explicit exit codes
- Use meaningful variable names
- Make scripts executable (`chmod +x`)

```bash
#!/bin/bash
# Description: Example script that demonstrates best practices

set -e  # Exit on error

readonly OUTPUT_DIR="/tmp/output"
readonly LOG_FILE="${OUTPUT_DIR}/script.log"

main() {
    echo "Starting script execution..."
    # Script logic here
    echo "Script completed successfully"
    exit 0
}

main "$@"
```

## Testing Guidelines

### Manual Testing

Before submitting a PR:

1. **Test locally** with `./gradlew bootRun`
2. **Test with Docker** using `docker-compose up --build`
3. **Verify all job types work**:
   - HTTP GET/POST/PUT/DELETE/PATCH jobs
   - Shell execution jobs
   - Manual job triggers
   - Job listing and status endpoints

### Testing Checklist

- [ ] Application starts without errors
- [ ] Existing jobs still work
- [ ] New features work as expected
- [ ] API endpoints return correct responses
- [ ] Shell scripts execute properly
- [ ] Error cases handled gracefully
- [ ] Logs are informative and not excessive

### Future: Automated Tests

We plan to add automated tests in the future. When available:
- Write unit tests for new services
- Add integration tests for API endpoints
- Ensure all tests pass before submitting PR

## Commit Message Guidelines

We follow conventional commit format for clear history:

### Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, no logic change)
- `refactor`: Code refactoring
- `perf`: Performance improvements
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

### Examples

```
feat(jobs): add support for PATCH HTTP method

Added PATCH method support to HttpRequestJob to enable partial
resource updates via scheduled jobs.

Closes #123
```

```
fix(shell): properly handle environment variable filtering

Fixed issue where non-whitelisted environment variables were
being passed to shell scripts, creating a security risk.

Fixes #456
```

```
docs(readme): update quick start instructions

Simplified quick start section and added troubleshooting tips
for common Docker issues.
```

### Guidelines

- Use imperative mood ("add" not "added" or "adds")
- Don't capitalize first letter of subject
- No period at the end of subject
- Keep subject line under 72 characters
- Reference issues in footer (Closes #123, Fixes #456)

## Pull Request Process

### Before Submitting

1. **Update from upstream**:
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

2. **Ensure your code works**:
   - Test locally
   - Test with Docker
   - Check for errors in logs

3. **Update documentation** if needed:
   - Update README.md if adding features
   - Add/update docs in `docs/` directory
   - Update CHANGELOG.md

4. **Commit your changes**:
   ```bash
   git add .
   git commit -m "feat(scope): your change description"
   ```

5. **Push to your fork**:
   ```bash
   git push origin feature/your-feature-name
   ```

### Creating the PR

1. Go to the original repository on GitHub
2. Click "New Pull Request"
3. Select your fork and branch
4. Fill in the PR template with:
   - **Description** of changes
   - **Motivation** for the change
   - **Testing** done
   - **Screenshots** if UI changes
   - **Related issues** (Closes #123)

### PR Title Format

Use the same format as commit messages:
```
feat(jobs): add PATCH method support
fix(shell): handle environment variables correctly
docs(contributing): add contribution guidelines
```

### Review Process

- Maintainers will review your PR
- Address any feedback or requested changes
- Keep the PR focused on a single change
- Be responsive to review comments
- Once approved, a maintainer will merge your PR

## Documentation

### When to Update Docs

Update documentation when you:
- Add a new feature
- Change existing behavior
- Add new configuration options
- Fix a bug that affects user-facing behavior

### Documentation Types

1. **README.md** - Quick start and overview
2. **docs/architecture/** - Architecture documentation
3. **docs/how-to/** - Step-by-step guides
4. **docs/reference/** - API reference (OpenAPI spec)
5. **examples/** - Runnable code examples
6. **CHANGELOG.md** - Version history

### Documentation Standards

- Use clear, concise language
- Include code examples
- Add diagrams where helpful (use Mermaid)
- Keep examples up to date
- Test all code examples

## Questions?

If you have questions about contributing:

- Open a GitHub issue with the "question" label
- Check existing issues and discussions
- Review the project documentation

## License

By contributing to CronManager, you agree that your contributions will be licensed under the MIT License.

---

Thank you for contributing to CronManager! Your efforts help make this project better for everyone.
