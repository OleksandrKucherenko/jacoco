# JaCoCo Gosu Distribution Builder

This directory contains scripts to create distributable archives from locally built JaCoCo artifacts.

## Prerequisites

Ensure you have compiled and installed JaCoCo to your local Maven repository:

```bash
cd /mnt/c/GIT/jacoco
./mvnw clean install
```

## Distribution Types

### 1. Binary Distribution (Official Release Format)

Creates a ZIP archive similar to what's available on the official [JaCoCo Releases](https://github.com/jacoco/jacoco/releases) page.

**Contents:**
- `/lib/` - All JaCoCo JAR files (agent, ant, cli, core, report)
- `/doc/` - Documentation and examples
- `/coverage/` - Code coverage reports
- `/test/` - Test reports

**Usage:**
```bash
./create-binary-distribution.sh
```

**Output:** `jacoco-gosu-<version>.zip`

### 2. Maven Repository Distribution

Creates a ZIP archive in Maven repository format for easy integration with existing Maven installations.

**Contents:**
- `repository/org/jacoco/` - Complete Maven repository structure with:
  - `*.jar` - Binary artifacts
  - `*-sources.jar` - Source code
  - `*-javadoc.jar` - API documentation
  - `*.pom` - Maven project descriptors
  - Maven internal metadata files are excluded for cleaner distribution

**Usage:**
```bash
./create-maven-repo-distribution.sh
```

**Output:** `jacoco-gosu-maven-repo-<version>.zip`

**Integration:**
```bash
# Overlay on existing Maven repository
cd ~/.m2
unzip -o /path/to/jacoco-gosu-maven-repo-<version>.zip

# Create standalone repository
mkdir my-maven-repo
cd my-maven-repo
unzip /path/to/jacoco-gosu-maven-repo-<version>.zip
```

## Build System Analysis

### Maven Assembly Process

The official JaCoCo distribution is built using Maven Assembly Plugin:

- **Configuration:** `/jacoco/pom.xml` and `/jacoco/assembly.xml`
- **Build phase:** `package`
- **Output:** `jacoco/target/jacoco-<qualified.bundle.version>.zip`

### Version Numbering

The `qualified.bundle.version` is constructed from:
- Base version: `0.8.14-SNAPSHOT+gosu.1`
- Build timestamp: `yyyyMMddhhmm` format
- Final format: `0.8.14.202511110117` (where `202511110117` is the timestamp)

This is calculated in `/org.jacoco.build/pom.xml` using the BeanShell Maven Plugin.

### CI/CD Pipeline

#### GitHub Actions (`.github/workflows/ci.yml`)
- Matrix builds across JDK versions (8, 11, 17, 21)
- Windows builds create and upload distribution artifacts
- Artifact path: `jacoco/target/*.zip`

#### Azure Pipelines (`.azure-pipelines/azure-pipelines.yml`)
- Extensive JDK version testing (5-26)
- Master branch builds deploy to Maven Central (Sonatype)
- SonarQube analysis on JDK 11 builds

### Included Artifacts

The Maven repository distribution includes **core runtime artifacts + parent POMs** (7 packages):

| Artifact | Description |
|----------|-------------|
| `org.jacoco.core` | Core coverage engine |
| `org.jacoco.report` | Report generation |
| `org.jacoco.agent` | Java agent API |
| `org.jacoco.ant` | Ant task integration |
| `org.jacoco.cli` | Command-line tools |
| `org.jacoco.build` | Parent POM with dependency management (required) |
| `root` | Root parent POM (required for POM resolution) |

**POM Hierarchy:**
```
root (top-level parent)
 └── org.jacoco.build (build configuration parent)
     ├── org.jacoco.core
     ├── org.jacoco.report
     ├── org.jacoco.agent
     ├── org.jacoco.ant
     └── org.jacoco.cli
```

**Why parent POMs are included:**
Local Maven builds preserve parent POM references. Maven/Gradle require these parent POMs to be available for dependency resolution. Official releases to Maven Central flatten POMs and remove parent references.

**Excluded from distribution:**
- Build/tooling: `jacoco`, `jacoco-maven-plugin`
- Test modules: `*.test.*`
- Documentation: `org.jacoco.examples`, `org.jacoco.doc`
- Internal: `org.jacoco.agent.rt`

## Script Details

Both scripts follow Test-Driven Development (TDD) principles with clear GIVEN/WHEN/THEN structure:

- **GIVEN:** Setup and configuration
- **WHEN:** Input validation and artifact detection
- **THEN:** Distribution creation and verification
- **AND:** Additional processing steps

### Error Handling

Scripts will exit with error messages if:
- Maven build artifacts are missing
- Version cannot be detected
- Source directories don't exist

### Output Verification

Both scripts provide:
- Progress indicators (✓/⚠ symbols)
- File/directory listings
- Size summaries
- Usage instructions
