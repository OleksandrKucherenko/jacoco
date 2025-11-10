JaCoCo Java Code Coverage Library
=================================

[![Build Status](https://dev.azure.com/jacoco-org/JaCoCo/_apis/build/status/JaCoCo?branchName=master)](https://dev.azure.com/jacoco-org/JaCoCo/_build/latest?definitionId=1&branchName=master)
[![Maven Central](https://img.shields.io/maven-central/v/org.jacoco/jacoco.svg)](http://search.maven.org/#search|ga|1|g%3Aorg.jacoco)

JaCoCo is a free Java code coverage library distributed under the Eclipse Public
License.

## Building from Source

### Prerequisites

* Java Development Kit (JDK) 5 or higher
* Apache Maven 3.6.0 or higher

### Compilation Instructions

To compile the JaCoCo project from source and run all tests:

```bash
./mvnw clean verify -f org.jacoco.build
```

### Custom Version Build

JaCoCo supports creating custom builds with specific version numbers for development, testing, or distribution purposes. This is useful when you need to:

* Create a custom build for your organization
* Test specific features or fixes
* Generate pre-release versions
* Add build metadata for tracking

#### Version Format

JaCoCo follows [Semantic Versioning](https://semver.org/) with optional build metadata:
```
MAJOR.MINOR.PATCH[-PRERELEASE][+BUILD.METADATA]
```

Examples:
* `1.0.0-SNAPSHOT+company.1` - Company snapshot build
* `0.8.14-RC1+experimental.feature-x` - Release candidate with feature info
* `0.8.14-SNAPSHOT+20241110.1530` - Timestamped snapshot
* `0.8.14-CUSTOM+gosu.1` - Custom build with identifier

#### Method 1: Command-line Parameters (Recommended)

This method doesn't require any file changes and is perfect for CI/CD pipelines:

```bash
# Basic custom version
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=1.0.0-SNAPSHOT \
  -Dcustom.snapshot.suffix=+mycompany.1 \
  -Pcustom-version

# Using SemVer format with build metadata
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-SNAPSHOT \
  -Dcustom.snapshot.suffix=+gosu.1 \
  -Pcustom-version

# Timestamped snapshot
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-SNAPSHOT \
  -Dcustom.snapshot.suffix=+$(date +%Y%m%d-%H%M) \
  -Pcustom-version

# Feature branch build
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-feature-branch \
  -Dcustom.snapshot.suffix=+$(git rev-parse --short HEAD) \
  -Pcustom-version
```

**Parameters:**
* `custom.version` - The base version (e.g., `0.8.14-SNAPSHOT`)
* `custom.snapshot.suffix` - Build metadata (e.g., `+gosu.1`)
* `-Pcustom-version` - Activates the custom version profile

#### Method 2: Maven Revision Override (Simple)

Quick and easy for one-off builds:

```bash
# Direct version override
./mvnw clean verify -f org.jacoco.build -Drevision=0.8.14-SNAPSHOT+gosu.1

# Release candidate
./mvnw clean verify -f org.jacoco.build -Drevision=0.8.14-RC1+experimental.2

# Development build
./mvnw clean verify -f org.jacoco.build -Drevision=0.8.14-DEV+$(git rev-parse --abbrev-ref HEAD)
```

#### Method 3: Direct Version Edit

For permanent custom versioning, edit the POM files directly:

1. **Edit the main build POM:**
```bash
nano org.jacoco.build/pom.xml
```

2. **Edit the root POM:**
```bash
nano pom.xml
```

3. **Change the version in both files:**
```xml
<!-- Change from: -->
<version>0.8.14</version>

<!-- To: -->
<version>0.8.14-SNAPSHOT+gosu.1</version>
```

4. **Build normally:**
```bash
./mvnw clean verify -f org.jacoco.build
```

#### Method 4: Using a Maven Profile (Advanced)

Create a custom profile in `org.jacoco.build/pom.xml`:

```xml
<profile>
  <id>my-company-build</id>
  <properties>
    <project.version>0.8.14-SNAPSHOT+mycompany.1</project.version>
  </properties>
</profile>
```

Then build with:
```bash
./mvnw clean verify -f org.jacoco.build -Pmy-company-build
```

#### Build Output

Custom builds will generate artifacts in the `target/` directories with your custom version:
* `org.jacoco.core/target/org.jacoco.core-0.8.14-SNAPSHOT+gosu.1.jar`
* `org.jacoco.agent/target/org.jacoco.agent-0.8.14-SNAPSHOT+gosu.1.jar`
* etc.

#### Best Practices

* **Use consistent naming** - Follow a clear pattern for your custom versions
* **Include build metadata** - Add identifiers for tracking (`+company`, `+feature`, `+timestamp`)
* **Document your changes** - Keep track of what makes your custom version different
* **Use CI/CD integration** - Automate custom builds for consistent results
* **Test thoroughly** - Ensure custom builds pass all tests before distribution

#### Examples for Different Use Cases

**Company Internal Build:**
```bash
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-SNAPSHOT \
  -Dcustom.snapshot.suffix=+mycompany.internal \
  -Pcustom-version
```

**Feature Development:**
```bash
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-feature-coverage-enhancement \
  -Dcustom.snapshot.suffix=+dev.$(git rev-parse --short HEAD) \
  -Pcustom-version
```

**Release Candidate:**
```bash
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-RC1 \
  -Dcustom.snapshot.suffix=+candidate.1 \
  -Pcustom-version
```

This command will:
* Clean any previous build artifacts
* Compile all 27 modules including core, report, agent, and test modules
* Run the comprehensive test suite with validation for Java 5, Java 7, Java 8, Kotlin, Groovy, and Scala
* Verify that all tests pass without failures

The build process includes extensive testing across multiple Java versions and language configurations to ensure maximum compatibility and reliability.

## Starting Points

*   I want to use JaCoCo → [Download](https://www.jacoco.org/jacoco/), [Maven](https://www.jacoco.org/jacoco/trunk/doc/maven.html), [Ant](https://www.jacoco.org/jacoco/trunk/doc/ant.html), [CLI](https://www.jacoco.org/jacoco/trunk/doc/cli.html), [Other](https://www.jacoco.org/jacoco/trunk/doc/integrations.html)
*   I want to know how JaCoCo works → [Documentation](http://www.jacoco.org/jacoco/trunk/doc/)
*   I have a question → [FAQ](http://www.jacoco.org/jacoco/trunk/doc/faq.html), [Documentation](http://www.jacoco.org/jacoco/trunk/doc/), [User Forum](https://groups.google.com/forum/?fromgroups=#!forum/jacoco)
*   I found a bug → [Bug Report](https://github.com/jacoco/jacoco/issues/new/choose)
*   I have an idea → [User Forum](https://groups.google.com/forum/?fromgroups=#!forum/jacoco), [Feature Request](https://github.com/jacoco/jacoco/issues/new/choose)
