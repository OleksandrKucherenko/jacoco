# JaCoCo Build System and CI/CD Pipeline Analysis

## Overview

This document provides a comprehensive analysis of how the JaCoCo project builds and produces distributable packages.

## Build System Architecture

### Maven Multi-Module Structure

```
jacoco/
├── pom.xml (root aggregator)
└── org.jacoco.build/
    └── pom.xml (parent POM with all build configuration)
        ├── org.jacoco.core
        ├── org.jacoco.report
        ├── org.jacoco.agent.rt
        ├── org.jacoco.agent
        ├── org.jacoco.ant
        ├── org.jacoco.cli
        ├── org.jacoco.examples
        ├── jacoco-maven-plugin
        ├── org.jacoco.doc
        └── jacoco (distribution assembly)
```

### Key Build Components

#### 1. Version Management (`org.jacoco.build/pom.xml`)

**Maven Properties:**
```xml
<release.version>0.8.14-SNAPSHOT+gosu.1</release.version>
<custom.version>${project.version}</custom.version>
```

**Version Qualification Process:**

Uses `build-helper-maven-plugin` and `beanshell-maven-plugin` to create qualified bundle version:

```javascript
// From lines 686-697 in org.jacoco.build/pom.xml
major = parsedVersion.majorVersion
minor = parsedVersion.minorVersion
incremental = parsedVersion.incrementalVersion
unqualifiedVersion = major + "." + minor + "." + incremental

qualifier = maven.build.timestamp  // Format: yyyyMMddhhmm
qualifiedVersion = unqualifiedVersion + "." + qualifier

// Example: 0.8.14.202511110117
```

This creates OSGi-compatible bundle versions with timestamp qualifiers.

#### 2. Distribution Assembly (`jacoco/assembly.xml`)

The Maven Assembly Plugin creates the distributable ZIP with the following structure:

**File Sets:**
- Documentation from `org.jacoco.doc/docroot` (HTML files, filtered)
- Generated documentation from `org.jacoco.doc/target/generated-resources/xml/xslt`
- Coverage reports from `org.jacoco.doc/target/site/jacoco-aggregate`
- Test reports from `org.jacoco.doc/target/junit`

**Dependency Sets:**

| Output File | Source Artifact | Purpose |
|------------|-----------------|---------|
| `lib/jacocoant.jar` | `org.jacoco.ant:nodeps` | Ant task (standalone) |
| `lib/jacococli.jar` | `org.jacoco.cli:nodeps` | CLI tool (standalone) |
| `lib/jacocoagent.jar` | `org.jacoco.agent:runtime` | Java agent runtime |
| `lib/org.jacoco.core-*.jar` | `org.jacoco.core` | Core library |
| `lib/org.jacoco.report-*.jar` | `org.jacoco.report` | Report generator |
| `lib/org.jacoco.agent-*.jar` | `org.jacoco.agent` | Agent API |
| `lib/org.jacoco.ant-*.jar` | `org.jacoco.ant` | Ant tasks with deps |
| `doc/api/` | `org.jacoco.doc:javadoc` | API documentation |
| `doc/examples/` | `org.jacoco.examples:zip` | Example code |

**Size Constraints:**
```xml
<requireFilesSize>
  <maxsize>4700000</maxsize>  <!-- ~4.5 MB -->
  <minsize>4100000</minsize>  <!-- ~3.9 MB -->
</requireFilesSize>
```

#### 3. OSGi Bundle Configuration

**Maven Bundle Plugin** generates OSGi metadata for all modules:

```xml
<Bundle-Version>${qualified.bundle.version}</Bundle-Version>
<Export-Package>
  *.internal*;x-internal:=true;version="${version;===;${Bundle-Version}}",
  *;version="${version;===;${Bundle-Version}}"
</Export-Package>
<Bundle-RequiredExecutionEnvironment>J2SE-1.5</Bundle-RequiredExecutionEnvironment>
```

## CI/CD Pipeline

### GitHub Actions (`.github/workflows/ci.yml`)

**Workflow Triggers:**
- Push to any branch
- Pull requests

**Build Matrix:**
- **Linux Builds:** JDK 8, 11, 17, 21
- **Compiler Variants:** Standard javac + Eclipse ECJ
- **Windows Build:** JDK 6 (for maximum backward compatibility)

**Linux Build Steps:**
```yaml
1. Checkout code
2. Setup Java (matrix JDK + JDK 17 for Maven)
3. Generate toolchains.xml for multi-version compilation
4. Run: ./mvnw verify -Djdk.version=$JDK -Dbytecode.version=$JDK
```

**Windows Build (Artifact Producer):**
```yaml
1. Setup JDK 6 + JDK 17
2. Build with: ./mvnw verify -Djdk.version=6 -Dbytecode.version=5
3. Upload artifact: jacoco/target/*.zip
```

**Why Windows for artifacts?**
- Ensures maximum backward compatibility (JDK 6)
- Tests Windows path handling
- Final artifact verified on oldest supported platform

### Azure Pipelines (`.azure-pipelines/azure-pipelines.yml`)

**Extended Build Matrix:**
- JDK versions: 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26
- ECJ variants for JDK 11, 17, 21, 23

**Special Build Profiles:**

1. **JDK 5 on master branch:**
   ```bash
   ./mvnw verify deploy:deploy -DdeployAtEnd
   ```
   - Builds with oldest Java version
   - Deploys to Sonatype OSSRH (Maven Central Staging)

2. **JDK 11 on master branch:**
   ```bash
   ./mvnw verify sonar:sonar
   ```
   - Performs SonarQube code quality analysis

**Deployment Configuration:**
```xml
<distributionManagement>
  <repository>
    <id>sonatype-nexus-staging</id>
    <url>https://ossrh-staging-api.central.sonatype.com/...</url>
  </repository>
  <snapshotRepository>
    <id>sonatype-nexus-snapshots</id>
    <url>https://central.sonatype.com/repository/maven-snapshots/</url>
  </snapshotRepository>
</distributionManagement>
```

## Build Phases and Goals

### Complete Build Command

```bash
./mvnw clean install
```

**Phase Breakdown:**

| Phase | Activities |
|-------|-----------|
| `validate` | - Check Maven version (≥3.9.11)<br>- Check Java version (≥17)<br>- Check license headers<br>- Parse version numbers<br>- Generate build number from Git |
| `compile` | - Compile Java sources<br>- Process resources (filter .properties files)<br>- Generate OSGi bundle manifest |
| `test` | - Run JUnit tests<br>- Collect code coverage |
| `package` | - Create JAR files<br>- Create source JARs<br>- Create javadoc JARs<br>- **Assemble distribution ZIP** (jacoco module) |
| `verify` | - Run integration tests<br>- Check code formatting (Spotless)<br>- Verify distribution size constraints |
| `install` | - Install to local Maven repository (`~/.m2/repository`) |

### Distribution Build Specifics

**In `jacoco` module:**
```xml
<plugin>
  <artifactId>maven-assembly-plugin</artifactId>
  <execution>
    <phase>package</phase>
    <goals>
      <goal>single</goal>
    </goals>
    <configuration>
      <finalName>jacoco-${qualified.bundle.version}</finalName>
      <descriptors>
        <descriptor>assembly.xml</descriptor>
      </descriptors>
    </configuration>
  </execution>
</plugin>
```

## Artifact Types

### Published to Maven Central

All modules publish these artifact types:

1. **Main JAR** (`artifactId-version.jar`)
   - Compiled bytecode
   - OSGi bundle metadata
   - Filtered resources

2. **Sources JAR** (`artifactId-version-sources.jar`)
   - Source code
   - Required for Maven Central

3. **Javadoc JAR** (`artifactId-version-javadoc.jar`)
   - API documentation
   - Required for Maven Central

4. **POM** (`artifactId-version.pom`)
   - Maven project descriptor
   - Dependency information

### Special Classifiers

- `runtime` - `org.jacoco.agent` runtime-only variant
- `nodeps` - `org.jacoco.ant` and `org.jacoco.cli` with shaded dependencies

## Bytecode Compatibility

### Target Bytecode Versions

The project uses Maven Toolchains to compile with different JDK versions while maintaining old bytecode targets:

**Default Targets:**
```xml
<bytecode.version>1.5</bytecode.version>
<maven.compiler.source>1.5</maven.compiler.source>
<maven.compiler.target>1.5</maven.compiler.target>
```

**Dynamic Adjustment:**
- JDK 9-11: bytecode 6
- JDK 12-19: bytecode 7
- JDK 20-22: bytecode 8
- JDK 23+: bytecode 8

**Why Java 5 bytecode?**
- Maximum compatibility
- JaCoCo can analyze any Java version from 1.5 to latest
- Runtime uses version-specific adaptation

### Maven Toolchains

Allows building with newer Maven (requires Java 17) while compiling for older targets:

```xml
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <id>8</id>
      <version>8</version>
    </provides>
    <configuration>
      <jdkHome>/path/to/jdk8</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
```

## Key Maven Plugins

| Plugin | Version | Purpose |
|--------|---------|---------|
| maven-assembly-plugin | 3.7.1 | Create distribution ZIP |
| maven-bundle-plugin | 6.0.0 | Generate OSGi metadata |
| maven-shade-plugin | 3.6.0 | Create uber-JARs (nodeps variants) |
| build-helper-maven-plugin | 3.6.1 | Parse version numbers |
| buildnumber-maven-plugin | 3.2.1 | Generate Git commit ID |
| beanshell-maven-plugin | 1.4 | Custom build logic |
| spotless-maven-plugin | 3.0.0 | Code formatting checks |
| maven-enforcer-plugin | 3.6.1 | Enforce build rules |

## Quality Assurance

### Code Coverage

JaCoCo measures its own code coverage:
- Coverage reports: `org.jacoco.doc/target/site/jacoco-aggregate/`
- Included in distribution: `/coverage/`

### Static Analysis

- **SonarQube:** Azure Pipelines JDK 11 builds
- **Spotless:** Enforces code formatting
- **License Headers:** Automated validation

### Testing Strategy

Multiple test modules for validation:
- `org.jacoco.core.test` - Core functionality
- `org.jacoco.core.test.validation.java5` through `.java21` - Language feature validation
- `org.jacoco.core.test.validation.kotlin` - Kotlin support
- `org.jacoco.core.test.validation.groovy` - Groovy support
- `org.jacoco.core.test.validation.scala` - Scala support

## Release Process

### Version Numbering Scheme

- **Development:** `0.8.14-SNAPSHOT+gosu.1`
- **Official Release:** `0.8.14` (without SNAPSHOT or custom suffix)
- **Bundle Qualified:** `0.8.14.202511110117` (with timestamp)

### Release Artifacts

Official releases on GitHub include:
1. **jacoco-VERSION.zip** - Complete distribution
2. **Source code** (automatically generated by GitHub)

## Custom Gosu Version Differences

Your custom version (`+gosu.1` suffix) indicates modifications to the original JaCoCo code.

**Key Differences in Build:**
- Version: `0.8.14-SNAPSHOT+gosu.1` (vs. upstream `0.8.14-SNAPSHOT`)
- Not published to Maven Central
- Stored in local Maven repository only
- Custom modifications tracked via version suffix

## Summary

The JaCoCo build system is sophisticated and designed for:
- **Maximum Compatibility:** Java 5 bytecode, tested on JDK 5-26
- **Quality:** Extensive testing, code coverage, static analysis
- **Reproducibility:** Timestamp-based versioning, Git commit tracking
- **Distribution:** Multiple formats (Maven, standalone ZIP)
- **Standards Compliance:** OSGi bundles, Maven Central requirements

The provided scripts in this directory replicate the official distribution process for local custom builds, enabling you to create your own JaCoCo distributions with the Gosu modifications.
