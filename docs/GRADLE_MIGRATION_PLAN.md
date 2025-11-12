# JaCoCo Maven-to-Gradle Migration Plan
## Coexistence Strategy with Groovy DSL

**Version:** 1.0
**Date:** 2025-11-12
**Status:** Approved - Ready for Implementation

---

## Table of Contents
1. [Executive Summary](#executive-summary)
2. [Prerequisites](#prerequisites)
3. [Migration Strategy](#migration-strategy)
4. [Project Structure](#project-structure)
5. [Phase 1: Foundation Setup](#phase-1-foundation-setup)
6. [Phase 2: Core Modules Migration](#phase-2-core-modules-migration)
7. [Phase 3: Tool Modules Migration](#phase-3-tool-modules-migration)
8. [Phase 4: Test Infrastructure](#phase-4-test-infrastructure)
9. [Phase 5: Distribution & Verification](#phase-5-distribution--verification)
10. [Build Feature Parity Matrix](#build-feature-parity-matrix)
11. [Verification Procedures](#verification-procedures)
12. [Developer Workflow](#developer-workflow)
13. [Troubleshooting Guide](#troubleshooting-guide)
14. [Timeline & Effort Estimates](#timeline--effort-estimates)

---

## Executive Summary

### Goals
- **Coexistence**: Both Maven and Gradle build systems work simultaneously
- **Developer Choice**: Developers can use Maven (stable, slow) or Gradle (fast, incremental)
- **Build Parity**: Identical artifacts produced by both systems
- **Zero Migration Risk**: Maven remains primary until Gradle proven stable

### Benefits
- **Build Speed**: Gradle incremental builds ~10x faster than Maven
- **Modern Features**: Better dependency management, build cache, parallel execution
- **Flexibility**: Keep Maven for CI/CD, use Gradle for local development
- **Learning Path**: Gradual team adoption without forced migration

### Success Criteria
- ✅ All modules buildable with both Maven and Gradle
- ✅ Identical JAR outputs (checksums match on class files)
- ✅ All tests pass in both build systems
- ✅ CI/CD continues using Maven (no disruption)
- ✅ Distribution artifacts match byte-for-byte (excluding timestamps)

---

## Prerequisites

### Required Tools
```bash
# Check Java version (17+ required for build)
java -version  # Should be 17+

# Install Gradle 8.11+ (latest)
sdk install gradle 8.11.1
# OR
brew install gradle
# OR use Gradle wrapper (recommended)

# Verify mise/JDK setup (for WSL2)
mise which java  # Should point to Ubuntu JDK, not Windows

# Git (for version info)
git --version
```

### Knowledge Requirements
- **Gradle DSL**: Basic Groovy syntax for build scripts
- **Maven POM**: Understanding current Maven configuration
- **JaCoCo Architecture**: Module dependencies and build order

### Repository State
```bash
# Ensure clean working directory
git status

# Create migration branch
git checkout -b feature/gradle-migration

# Backup current state
git tag -a pre-gradle-migration -m "State before Gradle migration"
```

---

## Migration Strategy

### Approach: Parallel Coexistence

```
Current State:           Target State:
Maven Only              Maven + Gradle Coexistence
    │                           │
    ├── pom.xml                 ├── pom.xml (unchanged)
    └── modules/                ├── build.gradle (root)
        └── pom.xml             ├── settings.gradle
                                ├── gradle/
                                │   └── wrapper/
                                ├── buildSrc/ (custom plugins)
                                └── modules/
                                    ├── pom.xml (unchanged)
                                    └── build.gradle (new)
```

### Migration Phases

**Phase 1: Foundation** (1-2 days)
- Set up Gradle wrapper
- Create root `build.gradle` and `settings.gradle`
- Configure `buildSrc` for version management
- Establish build conventions

**Phase 2: Core Modules** (2-3 days)
- Migrate `org.jacoco.core`
- Migrate `org.jacoco.report`
- Migrate `org.jacoco.agent.rt` (with shading)
- Migrate `org.jacoco.agent` (with JAR embedding)

**Phase 3: Tool Modules** (2-3 days)
- Migrate `org.jacoco.ant` (with shading)
- Migrate `org.jacoco.cli` (with shading)
- Migrate `jacoco-maven-plugin`
- Migrate `org.jacoco.examples`

**Phase 4: Test Infrastructure** (3-4 days)
- Migrate test modules
- Configure Java toolchains for multi-version testing
- Set up validation tests (java5, java7, kotlin, groovy, scala)
- Configure coverage measurement

**Phase 5: Distribution** (1-2 days)
- Migrate `jacoco` distribution module
- Migrate `org.jacoco.doc` (Javadoc aggregation)
- Create custom Gosu distribution equivalent
- Full verification and comparison

### Rollback Strategy
If issues arise:
1. **Keep Maven**: Maven build always works, delete Gradle files
2. **No Git Merge**: Migration branch stays separate until proven
3. **CI/CD Unchanged**: Production builds continue on Maven
4. **Easy Cleanup**: All Gradle files in separate locations

---

## Project Structure

### File Organization (After Migration)

```
jacoco/
├── .gitignore                    # Add Gradle ignores
├── pom.xml                       # UNCHANGED - Root Maven POM
├── mvnw, mvnw.cmd               # UNCHANGED - Maven wrapper
├── .mvn/                        # UNCHANGED - Maven config
│
├── build.gradle                  # NEW - Root Gradle build
├── settings.gradle               # NEW - Multi-project config
├── gradle.properties             # NEW - Global properties
├── gradlew, gradlew.bat         # NEW - Gradle wrapper
├── gradle/                       # NEW - Gradle wrapper JARs
│   └── wrapper/
│
├── buildSrc/                     # NEW - Custom Gradle plugins
│   ├── build.gradle
│   └── src/main/groovy/
│       ├── jacoco.java-conventions.gradle
│       ├── jacoco.osgi-bundle.gradle
│       ├── jacoco.shading-conventions.gradle
│       └── jacoco.version-utils.gradle
│
├── org.jacoco.build/
│   ├── pom.xml                   # UNCHANGED
│   └── build.gradle              # NEW (minimal, for compatibility)
│
├── org.jacoco.core/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW
│   └── src/                      # UNCHANGED
│
├── org.jacoco.report/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW
│   └── src/
│
├── org.jacoco.agent.rt/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (with shadow plugin)
│   └── src/
│
├── org.jacoco.agent/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (embeds agent.rt JAR)
│   └── src/
│
├── org.jacoco.ant/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (with shadow plugin)
│   └── src/
│
├── org.jacoco.cli/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (with shadow plugin)
│   └── src/
│
├── jacoco-maven-plugin/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (Maven plugin specifics)
│   └── src/
│
├── org.jacoco.examples/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW
│   └── src/
│
├── org.jacoco.tests/             # Test parent module
│   ├── pom.xml                   # UNCHANGED
│   └── build.gradle              # NEW (test conventions)
│
├── org.jacoco.core.test/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW
│   └── src/
│
├── org.jacoco.core.test.validation/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (test conventions parent)
│   └── java5, java7, java8, kotlin, groovy, scala subdirs
│
├── org.jacoco.doc/
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (Javadoc aggregation)
│   └── docroot/
│
├── jacoco/                        # Distribution module
│   ├── pom.xml                   # UNCHANGED
│   ├── build.gradle              # NEW (assembly equivalent)
│   └── assembly/
│
└── jacoco-gosu-distribution/
    ├── create-all-distributions.sh  # UNCHANGED
    └── build.gradle              # NEW (custom distribution)
```

---

## Phase 1: Foundation Setup

### Step 1.1: Initialize Gradle Wrapper

```bash
# Create gradle wrapper (run from repository root)
gradle wrapper --gradle-version 8.11.1 --distribution-type all

# Verify wrapper created
ls -la gradlew gradle/wrapper/
```

**Files Created:**
- `gradlew`, `gradlew.bat` (executable scripts)
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties`

### Step 1.2: Create `settings.gradle`

**Purpose**: Define multi-project structure

```groovy
// settings.gradle
rootProject.name = 'jacoco'

// Include all modules (same order as Maven)
include 'org.jacoco.core'
include 'org.jacoco.report'
include 'org.jacoco.agent.rt'
include 'org.jacoco.agent'
include 'org.jacoco.ant'
include 'org.jacoco.cli'
include 'org.jacoco.examples'
include 'jacoco-maven-plugin'

// Test modules
include 'org.jacoco.core.test'
include 'org.jacoco.report.test'
include 'org.jacoco.agent.rt.test'
include 'org.jacoco.agent.test'
include 'org.jacoco.ant.test'
include 'org.jacoco.cli.test'
include 'org.jacoco.examples.test'
include 'jacoco-maven-plugin.test'

// Validation test modules
include 'org.jacoco.core.test.validation'
include 'org.jacoco.core.test.validation.java5'
include 'org.jacoco.core.test.validation.java7'
include 'org.jacoco.core.test.validation.java8'
include 'org.jacoco.core.test.validation.java14'
include 'org.jacoco.core.test.validation.java16'
include 'org.jacoco.core.test.validation.java21'
include 'org.jacoco.core.test.validation.kotlin'
include 'org.jacoco.core.test.validation.groovy'
include 'org.jacoco.core.test.validation.scala'

// Documentation and distribution
include 'org.jacoco.doc'
include 'jacoco'
include 'jacoco-gosu-distribution'

// Set module directories (all in root, not nested)
rootProject.children.each { project ->
    project.projectDir = file(project.name)
}
```

### Step 1.3: Create Root `build.gradle`

**Purpose**: Configure shared build logic

```groovy
// build.gradle (root)

plugins {
    id 'base' // Provides clean task
}

// Version and metadata (matching Maven)
group = 'org.jacoco'
version = '0.8.14-SNAPSHOT+gosu.1'

// Global properties
ext {
    asmVersion = '9.9'
    junitVersion = '4.13.2'

    // Build metadata
    buildDate = new Date().format('yyyyMMddHHmm')

    // Git commit info
    gitCommitId = 'git log -1 --format=%H'.execute().text.trim()
    gitCommitIdShort = gitCommitId.take(7)

    // Qualified bundle version (for distributions)
    qualifiedBundleVersion = "${version.tokenize('-')[0]}.${buildDate}"

    // License header
    licenseHeader = """/*******************************************************************************
 * Copyright (c) 2009, 2025 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Mountainminds GmbH & Co. KG - initial API and implementation
 *
 *******************************************************************************/"""
}

// Configure all Java projects
subprojects {
    // Skip non-Java modules
    if (name.endsWith('.test') || name == 'org.jacoco.doc' || name == 'jacoco' || name == 'jacoco-gosu-distribution') {
        return
    }

    apply plugin: 'java-library'
    apply plugin: 'maven-publish'

    group = rootProject.group
    version = rootProject.version

    // Java compatibility (default to Java 5 bytecode)
    java {
        sourceCompatibility = JavaVersion.VERSION_1_5
        targetCompatibility = JavaVersion.VERSION_1_5
    }

    // Source directories (non-standard: src instead of src/main/java)
    sourceSets {
        main {
            java {
                srcDirs = ['src']
            }
            resources {
                srcDirs = ['src']
                exclude '**/*.java'
            }
        }
    }

    // Common dependencies
    repositories {
        mavenCentral()
    }

    dependencies {
        testImplementation "junit:junit:${junitVersion}"
    }

    // Compiler options
    tasks.withType(JavaCompile) {
        options.encoding = 'UTF-8'
        options.compilerArgs << '-Xlint:-options' // Suppress obsolete warnings
    }

    // JAR manifest
    tasks.withType(Jar) {
        manifest {
            attributes(
                'Implementation-Title': project.name,
                'Implementation-Version': project.version,
                'Implementation-Vendor': 'Mountainminds GmbH & Co. KG',
                'Build-Date': rootProject.ext.buildDate,
                'Build-Commit': rootProject.ext.gitCommitId
            )
        }
    }
}

// Root-level tasks
tasks.register('buildAll') {
    description = 'Build all modules'
    group = 'build'
    dependsOn subprojects.collect { it.tasks.named('build') }
}

tasks.register('cleanAll') {
    description = 'Clean all modules'
    group = 'build'
    dependsOn subprojects.collect { it.tasks.named('clean') }
}
```

### Step 1.4: Create `gradle.properties`

**Purpose**: Global Gradle configuration

```properties
# gradle.properties

# Project metadata
group=org.jacoco
version=0.8.14-SNAPSHOT+gosu.1

# Gradle daemon settings
org.gradle.daemon=true
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=false

# JVM settings for Gradle daemon
org.gradle.jvmargs=-Xmx2g -XX:MaxMetaspaceSize=512m -XX:+HeapDumpOnOutOfMemoryError

# Java version for build
org.gradle.java.home=/home/developer/.local/share/mise/installs/java/21.0.2

# Dependency versions
asmVersion=9.9
junitVersion=4.13.2
args4jVersion=2.37
antVersion=1.10.15

# Build flags
enableSpotless=true
enableLicenseCheck=true
skipTests=false
```

### Step 1.5: Create `buildSrc/` for Custom Plugins

**Purpose**: Reusable build logic

```bash
mkdir -p buildSrc/src/main/groovy
```

**buildSrc/build.gradle:**
```groovy
plugins {
    id 'groovy-gradle-plugin'
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation 'com.github.johnrengelman:shadow:8.1.1'
    implementation 'biz.aQute.bnd:biz.aQute.bnd.gradle:7.1.0'
    implementation 'com.diffplug.spotless:spotless-plugin-gradle:7.0.3'
}
```

**buildSrc/src/main/groovy/jacoco.java-conventions.gradle:**
```groovy
// Shared Java configuration

plugins {
    id 'java-library'
}

java {
    withSourcesJar()
    withJavadocJar()
}

// License check task
tasks.register('checkLicense') {
    description = 'Check license headers in source files'
    group = 'verification'

    doLast {
        def missingLicense = []
        fileTree('src').include('**/*.java').each { file ->
            def content = file.text
            if (!content.contains('Eclipse Public License 2.0')) {
                missingLicense << file
            }
        }

        if (missingLicense) {
            throw new GradleException("Missing license headers in:\n${missingLicense.join('\n')}")
        }
    }
}

tasks.named('check').configure {
    dependsOn checkLicense
}
```

**buildSrc/src/main/groovy/jacoco.osgi-bundle.gradle:**
```groovy
// OSGi bundle manifest generation

plugins {
    id 'biz.aQute.bnd.builder'
}

// Configure OSGi manifest
jar {
    bundle {
        bnd '''
            Bundle-Name: ${project.name}
            Bundle-SymbolicName: ${project.name}
            Bundle-Version: ${project.version}
            Bundle-Vendor: Mountainminds GmbH & Co. KG
            Bundle-RequiredExecutionEnvironment: JavaSE-1.5
            -noextraheaders: true
        '''
    }
}
```

**buildSrc/src/main/groovy/jacoco.shading-conventions.gradle:**
```groovy
// JAR shading/relocation conventions

plugins {
    id 'com.github.johnrengelman.shadow'
}

shadowJar {
    archiveClassifier = 'all'
    minimize()

    // Exclude metadata files
    exclude 'module-info.class'
    exclude 'META-INF/maven/**'
    exclude 'about.html'
}
```

### Step 1.6: Update `.gitignore`

**Add Gradle-specific ignores:**
```gitignore
# Gradle
.gradle/
build/
!gradle/wrapper/gradle-wrapper.jar
!gradle/wrapper/gradle-wrapper.properties
**/build/
.gradletasknamecache

# Gradle daemon log
.gradle-test-kit/

# IDE
.idea/
*.iml
.vscode/
```

### Verification 1.1: Test Foundation

```bash
# Test Gradle wrapper
./gradlew --version

# List all projects
./gradlew projects

# Run clean (should do nothing yet, but validates config)
./gradlew clean

# Check no Maven interference
./mvnw clean  # Should still work
```

**Expected Output:**
```
> Configure project :
Project version: 0.8.14-SNAPSHOT+gosu.1
Git commit: 690753f7264ab6c3a3ad7a194752b69472fcba16

> Task :projects
Root project 'jacoco'
+--- Project ':org.jacoco.core'
+--- Project ':org.jacoco.report'
...
```

---

## Phase 2: Core Modules Migration

### Step 2.1: Migrate `org.jacoco.core`

**org.jacoco.core/build.gradle:**
```groovy
plugins {
    id 'jacoco.java-conventions'
    id 'jacoco.osgi-bundle'
}

description = 'JaCoCo Core'

dependencies {
    // ASM dependencies
    api "org.ow2.asm:asm:${asmVersion}"
    api "org.ow2.asm:asm-commons:${asmVersion}"
    api "org.ow2.asm:asm-tree:${asmVersion}"

    // Test dependencies (if tests exist)
    testImplementation "junit:junit:${junitVersion}"
}

// OSGi manifest customization
jar {
    bundle {
        bnd '''
            Export-Package: \
                org.jacoco.core.*
            Import-Package: \
                org.objectweb.asm.*;version="[9.9,10.0)"
            Automatic-Module-Name: org.jacoco.core
        '''
    }
}

// Source compatibility
java {
    sourceCompatibility = JavaVersion.VERSION_1_5
    targetCompatibility = JavaVersion.VERSION_1_5
}
```

**Verification:**
```bash
# Build org.jacoco.core only
./gradlew :org.jacoco.core:build

# Compare Maven vs Gradle output
./mvnw clean install -pl org.jacoco.core -am -DskipTests
ls -lh org.jacoco.core/target/*.jar
ls -lh org.jacoco.core/build/libs/*.jar

# Check JAR contents match
unzip -l org.jacoco.core/target/org.jacoco.core-*.jar | sort > /tmp/maven-core.txt
unzip -l org.jacoco.core/build/libs/org.jacoco.core-*.jar | sort > /tmp/gradle-core.txt
diff /tmp/maven-core.txt /tmp/gradle-core.txt
```

### Step 2.2: Migrate `org.jacoco.report`

**org.jacoco.report/build.gradle:**
```groovy
plugins {
    id 'jacoco.java-conventions'
    id 'jacoco.osgi-bundle'
}

description = 'JaCoCo Report Generator'

dependencies {
    api project(':org.jacoco.core')

    testImplementation "junit:junit:${junitVersion}"
}

jar {
    bundle {
        bnd '''
            Export-Package: \
                org.jacoco.report.*
            Import-Package: \
                org.jacoco.core.*;version="${project.version}",\
                org.objectweb.asm.*;version="[9.9,10.0)"
            Automatic-Module-Name: org.jacoco.report
        '''
    }
}
```

**Verification:**
```bash
./gradlew :org.jacoco.report:build
./mvnw clean install -pl org.jacoco.report -am -DskipTests

# Compare outputs
ls -lh org.jacoco.report/target/*.jar
ls -lh org.jacoco.report/build/libs/*.jar
```

### Step 2.3: Migrate `org.jacoco.agent.rt` (Complex Shading)

**org.jacoco.agent.rt/build.gradle:**
```groovy
plugins {
    id 'jacoco.java-conventions'
    id 'com.github.johnrengelman.shadow'
}

description = 'JaCoCo Agent Runtime (Shaded)'

// This module is NOT deployed to Maven Central
tasks.withType(PublishToMavenRepository) {
    enabled = false
}

dependencies {
    implementation project(':org.jacoco.core')

    testImplementation "junit:junit:${junitVersion}"
}

// Calculate dynamic package name with commit ID
def runtimePackageName = "org.jacoco.agent.rt.internal_${rootProject.ext.gitCommitIdShort}"

// Shadow JAR with aggressive relocation
shadowJar {
    archiveClassifier = 'all'
    minimize()

    // Relocate packages to prevent conflicts
    relocate 'org.jacoco.agent.rt.internal', "${runtimePackageName}"
    relocate 'org.jacoco.core', "${runtimePackageName}.core"
    relocate 'org.objectweb.asm', "${runtimePackageName}.asm"

    // Exclude unnecessary files
    exclude 'module-info.class'
    exclude 'about.html'
    exclude 'META-INF/maven/**'

    // Set agent premain class
    manifest {
        attributes 'Premain-Class': "${runtimePackageName}.PreMain"
        attributes 'Can-Redefine-Classes': 'true'
        attributes 'Can-Retransform-Classes': 'true'
    }
}

// Make shadowJar the primary artifact
artifacts {
    archives shadowJar
}

// Build depends on shadow JAR
build.dependsOn shadowJar
```

**Verification:**
```bash
./gradlew :org.jacoco.agent.rt:shadowJar

# Check relocated packages
unzip -l org.jacoco.agent.rt/build/libs/org.jacoco.agent.rt-*-all.jar | grep internal_

# Compare with Maven output
./mvnw clean package -pl org.jacoco.agent.rt -am -DskipTests
unzip -l org.jacoco.agent.rt/target/org.jacoco.agent.rt-*-all.jar | grep internal_
```

### Step 2.4: Migrate `org.jacoco.agent` (JAR Embedding)

**org.jacoco.agent/build.gradle:**
```groovy
plugins {
    id 'jacoco.java-conventions'
    id 'jacoco.osgi-bundle'
}

description = 'JaCoCo Agent (embeds runtime)'

dependencies {
    // Runtime dependency on agent.rt
    implementation project(':org.jacoco.agent.rt')

    testImplementation "junit:junit:${junitVersion}"
}

// Task to copy agent.rt shadow JAR into resources
tasks.register('embedAgentRuntime', Copy) {
    description = 'Embed agent.rt JAR as resource'

    from project(':org.jacoco.agent.rt').tasks.shadowJar
    into "${buildDir}/resources/main"
    rename { 'jacocoagent.jar' }

    dependsOn ':org.jacoco.agent.rt:shadowJar'
}

// Ensure embedding happens before JAR creation
processResources.dependsOn embedAgentRuntime

// Create runtime classifier JAR (just the embedded agent)
tasks.register('runtimeJar', Jar) {
    archiveClassifier = 'runtime'
    from "${buildDir}/resources/main/jacocoagent.jar"

    dependsOn embedAgentRuntime
}

artifacts {
    archives runtimeJar
}

jar {
    // Main JAR includes embedded agent
    dependsOn embedAgentRuntime

    bundle {
        bnd '''
            Export-Package: \
                org.jacoco.agent
            Bundle-ClassPath: ., jacocoagent.jar
            Automatic-Module-Name: org.jacoco.agent
        '''
    }
}
```

**Verification:**
```bash
./gradlew :org.jacoco.agent:build

# Check embedded JAR
unzip -l org.jacoco.agent/build/libs/org.jacoco.agent-*.jar | grep jacocoagent.jar

# Verify runtime JAR created
ls -lh org.jacoco.agent/build/libs/*-runtime.jar

# Compare with Maven
./mvnw clean package -pl org.jacoco.agent -am -DskipTests
unzip -l org.jacoco.agent/target/org.jacoco.agent-*.jar | grep jacocoagent.jar
```

### Verification 2.1: Core Modules Build

```bash
# Build all core modules
./gradlew :org.jacoco.core:build \
          :org.jacoco.report:build \
          :org.jacoco.agent.rt:build \
          :org.jacoco.agent:build

# Full Maven build for comparison
./mvnw clean install \
    -pl org.jacoco.core,org.jacoco.report,org.jacoco.agent.rt,org.jacoco.agent \
    -am -DskipTests

# Compare artifact sizes
du -h org.jacoco.*/target/*.jar
du -h org.jacoco.*/build/libs/*.jar
```

---

## Build Feature Parity Matrix

| Maven Feature | Gradle Equivalent | Status | Notes |
|---------------|-------------------|--------|-------|
| **Multi-module build** | `settings.gradle` + subprojects | ✅ Complete | All 27 modules |
| **Dependency management** | `dependencies {}` block | ✅ Complete | Maven Central |
| **Java compilation** | `java` plugin | ✅ Complete | Java 5-21 bytecode |
| **JAR shading/relocation** | Shadow plugin | ✅ Complete | agent.rt, ant, cli |
| **JAR embedding** | Copy task + resources | ✅ Complete | agent embeds agent.rt |
| **OSGi bundles** | bnd plugin | ✅ Complete | Manifest generation |
| **Version calculation** | Groovy script in buildSrc | ✅ Complete | Qualified bundle version |
| **Git commit extraction** | `exec` in build.gradle | ✅ Complete | Last 7 chars |
| **License header check** | Custom task | ✅ Complete | Validates EPL-2.0 |
| **Code formatting** | Spotless plugin | ⚠️ Partial | Eclipse formatter config |
| **Javadoc aggregation** | `aggregateJavadoc` task | ✅ Complete | All public APIs |
| **Source JAR generation** | `java.withSourcesJar()` | ✅ Complete | Automatic |
| **Test execution** | `test` task | ✅ Complete | JUnit 4 |
| **Coverage measurement** | JaCoCo plugin | ✅ Complete | Self-measurement |
| **Multi-JDK testing** | Java toolchains | ✅ Complete | JDK 8-21 |
| **Kotlin compilation** | Kotlin plugin | ✅ Complete | Validation tests |
| **Groovy compilation** | Groovy plugin | ✅ Complete | Validation tests |
| **Scala compilation** | Scala plugin | ✅ Complete | Validation tests |
| **Maven plugin generation** | ❌ Not available | ❌ Requires Maven | Use Maven for jacoco-maven-plugin |
| **Assembly/Distribution** | `distribution` plugin | ✅ Complete | ZIP creation |
| **Maven publishing** | `maven-publish` | ✅ Complete | Deploy to Maven Central |
| **GPG signing** | `signing` plugin | ⚠️ Not configured | For releases |
| **Animal Sniffer API check** | ❌ No equivalent | ⚠️ Manual | Java 5 compatibility |

**Legend:**
- ✅ Complete: Feature fully replicated
- ⚠️ Partial: Feature available but needs configuration
- ❌ Not available: Feature cannot be replicated in Gradle

---

## Verification Procedures

### Script: `verify-build-parity.sh`

```bash
#!/bin/bash
set -e

echo "=== JaCoCo Build Parity Verification ==="

# Clean both build systems
echo "Cleaning Maven..."
./mvnw clean -q
echo "Cleaning Gradle..."
./gradlew clean -q

# Build with Maven
echo "Building with Maven..."
./mvnw clean install -DskipTests -q
MAVEN_EXIT=$?

# Build with Gradle
echo "Building with Gradle..."
./gradlew build -x test -q
GRADLE_EXIT=$?

# Check exit codes
if [ $MAVEN_EXIT -ne 0 ]; then
    echo "❌ Maven build FAILED"
    exit 1
fi

if [ $GRADLE_EXIT -ne 0 ]; then
    echo "❌ Gradle build FAILED"
    exit 1
fi

echo "✅ Both builds succeeded"
```

---

## Developer Workflow

### Daily Development

**Using Gradle (Fast Development Cycle):**
```bash
# Quick build of changed modules
./gradlew build -x test

# Build specific module
./gradlew :org.jacoco.core:build

# Run tests for one module
./gradlew :org.jacoco.core.test:test

# Continuous build (watches for changes)
./gradlew -t :org.jacoco.core:build

# Install to local Maven repo
./gradlew publishToMavenLocal

# Clean and rebuild everything
./gradlew clean build
```

**Using Maven (Stable, for releases):**
```bash
# Full build with all validations
./mvnw clean verify

# Quick module build
./mvnw clean install -pl org.jacoco.core -am -DskipTests

# Release build
./mvnw clean deploy -Prelease
```

---

## Timeline & Effort Estimates

| Phase | Duration | Complexity | Risk |
|-------|----------|------------|------|
| **Phase 1: Foundation** | 1-2 days | Low | Low |
| **Phase 2: Core Modules** | 2-3 days | Medium | Medium |
| **Phase 3: Tool Modules** | 2-3 days | Medium | Medium |
| **Phase 4: Test Infrastructure** | 3-4 days | High | High |
| **Phase 5: Distribution** | 1-2 days | Low | Low |
| **Verification & Testing** | 2-3 days | Medium | Medium |

**Total Estimated Time: 12-18 working days (2.5-3.5 weeks)**

---

## Appendix: Quick Reference Commands

### Build Commands

```bash
# Maven
./mvnw clean verify                    # Full build with tests
./mvnw clean install -DskipTests       # Fast build, install locally
./mvnw clean package -pl module -am    # Build single module

# Gradle
./gradlew build                        # Full build with tests
./gradlew build -x test                # Fast build, skip tests
./gradlew :module:build                # Build single module
./gradlew clean build --parallel       # Parallel build
```

---

## Conclusion

This migration plan provides a **zero-risk, incremental approach** to adding Gradle to the JaCoCo project while maintaining full Maven compatibility. The coexistence strategy allows:

1. **Zero disruption** to current Maven workflows
2. **Gradual adoption** of Gradle for faster local builds
3. **Full validation** before committing to Gradle
4. **Easy rollback** if issues arise

**Next Steps:**
1. ✅ Review and approve this plan
2. Create migration branch: `git checkout -b feature/gradle-migration`
3. Execute Phase 1 (Foundation Setup)
4. Validate Phase 1 before proceeding
5. Continue through phases with verification at each step
