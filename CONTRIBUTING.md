# Contributing to DimensionGate

Thanks for your interest in contributing to DimensionGate!

## Development Setup

1. Install **JDK 21** and **Gradle 8.10+**.
2. Clone the repository and run the test suite:
   ```bash
   gradle test
   ```
3. Build a test JAR with `gradle build` and drop the artifact from `build/libs/` into a local Paper 1.21.4+ test server.

## Pull Request Guidelines

- Keep changes focused and scoped to a single bug fix or feature.
- Add or update JUnit 5 tests in `src/test/java` when modifying gating or scheduling logic.
- Avoid blocking I/O on the Paper main server thread.
- Run `gradle check` before opening a pull request.
