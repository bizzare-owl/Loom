# Repository Guidelines

## Project Structure & Module Organization

```
src/
├── main/java/com/github/bizzareowl/loom/
│   ├── LoomApplication.java          # Spring Boot entry point
│   └── integrations/config/          # Integration configuration models & parsers
├── main/resources/
│   └── application.yaml              # Spring configuration
└── test/java/com/github/bizzareowl/loom/
    └── [mirrors main structure]
```

Source code lives under `src/main/java` following the reverse-domain naming convention (`com.github.bizzareowl.loom`). Test sources mirror this layout under `src/test/java`.

## Build, Test, and Development Commands

| Command | Description |
|---|---|
| `./gradlew build` | Compile, test, and package the application |
| `./gradlew test` | Run the full test suite |
| `./gradlew bootRun` | Start the Spring Boot application locally |
| `./gradlew clean` | Remove the `build/` directory |

Use `./gradlew.bat` on Windows or the `./gradlew` script on Unix-like systems.

## Coding Style & Naming Conventions

- **Language:** Java 25
- **Build:** Gradle Kotlin DSL (`*.kts`)
- **Indentation:** 4 spaces (standard for Java)
- **Naming:** Classes use `PascalCase`; methods and fields use `camelCase`; constants use `UPPER_SNAKE_CASE`
- **Lombok:** Used for boilerplate reduction (`@Getter`, `@Setter`, etc.). Annotation processors are configured in `build.gradle.kts` — ensure your IDE has the Lombok plugin enabled
- **Configuration:** YAML-based (`application.yaml`, custom YAML parsers under `integrations.config.parser`)

## Testing Guidelines

- **Framework:** JUnit 5 (via JUnit Platform)
- **Additional:** Testcontainers (`testcontainers-junit-jupiter`) for integration tests
- **Run tests:** `./gradlew test`
- Test classes should mirror production class names (e.g., `UserServiceTest` for `UserService`)
- Place tests in the matching package under `src/test/java`

## Commit & Pull Request Guidelines

The repository is in early stages (no commits yet). Adopt conventional commit messages:

```
<type>(<scope>): <subject>

type: feat, fix, docs, refactor, chore, test
scope: module or component being changed (e.g., integrations, config)
subject: imperative, lowercase, no period — e.g., "add YAML config parser"
```

Example: `feat(config): add YAML integration config parser`

## Optional: Architecture Overview

Loom is a Spring Boot application focused on **integrations** — pluggable data integration pipelines defined via YAML configuration. Key concepts:

- **`Integration` / `LoomIntegration`** — top-level integration definitions
- **`CanonicalData` / `IntegrationBody`** — data schema models (canonical output vs. request body)
- **`IntegrationConfigParser`** — SPI for loading integration configs (YAML implementation provided)
- **`DataFieldType`** — typed field definitions for canonical data and request bodies
