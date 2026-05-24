# Upgrade Plan: opengl-java-class (20260519131853)

- **Generated**: 2026-05-19 13:18:53
- **HEAD Branch**: N/A
- **HEAD Commit ID**: N/A

## Available Tools

**JDKs**
- JDK 17: not available (baseline will be skipped)
- JDK 25.0.2: C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot\bin (required by steps 1,4)

**Build Tools**
- Maven 3.9.14: C:\Program Files\Maven\bin → **<TO_BE_UPGRADED>** to Maven 4.0+ (required for Java 25)

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: appmod/java-upgrade-20260519131853
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java: upgrade project runtime and compilation target to Java 25 (latest LTS requested)

## Technology Stack

| Technology/Dependency    | Current | Min Compatible | Why Incompatible                               |
| ------------------------ | ------- | -------------- | ---------------------------------------------- |
| Java                     | 17      | 25             | User requested upgrade to latest LTS           |
| Maven (system)           | 3.9.14  | 4.0.0          | Maven 3.9.x may not fully support Java 25 toolchain and lifecycle changes |
| maven-compiler-plugin    | 3.8.0   | 3.11.0         | Older plugin versions may not support `release`/javac flags for Java 25 |
| exec-maven-plugin        | 3.1.0   | 3.1.0+         | Likely OK, but will validate runtime execution arguments for native libs |
| LWJGL (org.lwjgl)        | 3.3.3   | 3.3.3+         | Native binaries must be compatible with JVM; confirm at runtime |

## Derived Upgrades

- Upgrade `maven-compiler-plugin` from 3.8.0 → 3.11.0 (or latest compatible) to support Java 25 `release` flag.
- Upgrade system Maven to 4.0+ (or install Maven 4 locally) or switch to Maven Wrapper pointing to 4.x.
- Update `maven.compiler.source`, `maven.compiler.target`, and `<release>` to 25 in `pom.xml`.

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|-----------|---------|--------|--------|--------|
| pom.xml | maven.compiler.source/target | 17 | upgrade | 25 | User requested Java 25 target |
| pom.xml | maven-compiler-plugin | 3.8.0 | upgrade | 3.11.0 | Ensure plugin supports Java 25 compilation |
| System | Maven | 3.9.14 | upgrade | 4.0.0+ | Required for Java 25 toolchain compatibility per guidelines |

### Source Code Changes

- No mandatory source-code rewrites identified for Java language changes. Keep an eye on reflection/internal API usage (none detected in quick scan).

### Configuration Changes

- `pom.xml` properties and plugin `<release>` must be updated to `25`.

### CI/CD Changes

- No CI files detected in repository. If present, update JDK versions in CI to 25.

### Risks & Warnings

- **Maven upgrade required**: System Maven is 3.9.14; Java 25 guidance prefers Maven 4.0+. We'll mark Maven upgrade as required; if user prefers not to upgrade system Maven, we can add a `mvnw` wrapper pinned to Maven 4.x.
- **Baseline skip**: The current `pom.xml` targets Java 17 but local JDK 17 is not installed; baseline compilation/tests will be skipped.
- **LWJGL natives**: Native classifiers are Windows-specific; JVM upgrades may change native library loading behavior. Test run required.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: Ensure required JDK and build tools are available to compile and run with Java 25.
  - **Changes to Make**: Install/verify JDK 25 (present) and install/upgrade Maven to 4.0+ or add Maven Wrapper pointing to 4.x.
  - **Verification**: `mvn -v` should report Maven 4.x; `java -version` should report Java 25.

- Step 2: Baseline (SKIPPED if base JDK missing)
  - **Rationale**: Capture current test pass rate before upgrade.
  - **Changes to Make**: Run `mvn clean test` with base JDK.
  - **Verification**: Display baseline test pass rate. (Will be skipped: base JDK not found)

- Step 3: Update `pom.xml` to Java 25 and plugin versions
  - **Rationale**: Make project compile against Java 25.
  - **Changes to Make**: Update `maven.compiler.source`, `maven.compiler.target`, `<release>`, and bump `maven-compiler-plugin` to 3.11.0+.
  - **Verification**: `mvn -DskipTests clean test-compile` with JDK 25 should succeed.

- Step 4: Compile and fix issues
  - **Rationale**: Resolve any compilation or API compatibility issues introduced by Java 25.
  - **Changes to Make**: Apply code fixes, update dependencies if required.
  - **Verification**: `mvn -DskipTests clean test-compile` success.

- Step 5: Run full tests and final validation
  - **Rationale**: Ensure all tests pass on Java 25.
  - **Changes to Make**: Fix failing tests or adjust test environment.
  - **Verification**: `mvn clean test` — 100% pass rate required.

- Step 6: Documentation and cleanup
  - **Rationale**: Update `README.md` and note Java 25 requirement.
  - **Changes to Make**: Update docs and create `summary.md`.
  - **Verification**: Files updated and added in `.github/java-upgrade/20260519131853/`.

---

Next: I'll update `pom.xml` to set Java 25 and bump the `maven-compiler-plugin` to 3.11.0 so the project is ready for compilation with JDK 25.
