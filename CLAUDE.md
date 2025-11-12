# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

JaCoCo is a free Java code coverage library distributed under the Eclipse Public License. It provides bytecode instrumentation and analysis to measure code coverage during testing.

## Build System

JaCoCo uses Apache Maven with a multi-module structure (27 modules total).

### Essential Build Commands

**Full build with all tests:**
```bash
./mvnw clean verify -f org.jacoco.build
```

**Quick build without tests:**
```bash
./mvnw clean install -DskipTests -f org.jacoco.build
```

**Run tests for a specific module:**
```bash
./mvnw test -pl org.jacoco.core.test
```

**Custom version build (for forks/custom distributions):**
```bash
# Using command-line parameters (recommended)
./mvnw clean verify -f org.jacoco.build \
  -Dcustom.version=0.8.14-SNAPSHOT \
  -Dcustom.snapshot.suffix=+myorg.1 \
  -Pcustom-version

# Or direct revision override
./mvnw clean verify -f org.jacoco.build -Drevision=0.8.14-SNAPSHOT+myorg.1
```

## Architecture

### Core Modules (build order matters)

1. **org.jacoco.core** - Core coverage analysis engine
   - `org.jacoco.core.analysis` - Coverage analysis API
   - `org.jacoco.core.data` - Coverage data structures
   - `org.jacoco.core.instr` - Bytecode instrumentation
   - `org.jacoco.core.internal.analysis.filter` - Filters for excluding compiler-generated code
   - `org.jacoco.core.runtime` - Runtime data collection

2. **org.jacoco.report** - Report generation (HTML, XML, CSV)

3. **org.jacoco.agent.rt** - Runtime agent (embeds into org.jacoco.agent)

4. **org.jacoco.agent** - Java agent for runtime instrumentation

5. **org.jacoco.ant** - Ant task integration

6. **org.jacoco.cli** - Command-line interface

7. **org.jacoco.examples** - Usage examples

8. **jacoco-maven-plugin** - Maven plugin

### Test Modules

- **org.jacoco.core.test** - Core unit tests
- **org.jacoco.core.test.validation** - Validation tests
- **org.jacoco.core.test.validation.java[5,7,8,14,16,21]** - Java version-specific validation
- **org.jacoco.core.test.validation.[groovy,kotlin,scala]** - Language-specific validation
- **org.jacoco.[agent,ant,cli,report].test** - Component tests
- **jacoco-maven-plugin.test** - Maven plugin integration tests

## Key Architectural Patterns

### Filter System

JaCoCo uses filters to exclude compiler-generated code from coverage reports. Filters implement `IFilter` interface and extend `AbstractMatcher` for bytecode pattern matching.

**Important:** When writing filters:
- Always check for `null` after calling `next()` - instruction traversal can reach method end
- Gosu and other languages generate variable bytecode patterns (optional instructions, labels/frames at method boundaries)
- Use defensive null checks before calling `cursor.getOpcode()` or `cursor.getNext()`

Example from GosuNullSafetyFilter fixes (see docs/GOSU_FILTER_NPE_FIX.md):
```java
next();
if (cursor == null) {
    return false;  // Reached method end
}
// Now safe to use cursor
```

### Bytecode Analysis Flow

1. **Instrumentation** (offline or runtime via agent)
   - ASM library used for bytecode manipulation
   - Probe insertion at control flow points

2. **Execution Data Collection**
   - Runtime tracks which probes were executed
   - Data stored in `.exec` files

3. **Analysis & Reporting**
   - Correlate execution data with class files
   - Apply filters to exclude synthetic code
   - Generate coverage metrics and reports

## Testing

JaCoCo has extensive validation tests across multiple Java versions and languages. The build automatically runs tests against Java 5, 7, 8, 14, 16, 21 bytecode as well as Groovy, Kotlin, and Scala.

**Run specific test:**
```bash
./mvnw test -pl org.jacoco.core.test -Dtest=AnalyzerTest
```

**Run all validation tests:**
```bash
./mvnw verify -pl org.jacoco.core.test.validation
```

## Custom Distributions

This fork includes custom Gosu language support. The custom version follows semantic versioning with build metadata:
- Current: `0.8.14-SNAPSHOT+gosu.1`
- Location: `jacoco-gosu-distribution/`

After making changes, rebuild distributions:
```bash
cd jacoco-gosu-distribution
./create-all-distributions.sh  # If script exists
```

## Important Notes

- **Build file:** Always use `./mvnw -f org.jacoco.build` (not root pom.xml directly)
- **Module order:** org.jacoco.agent.rt must build before org.jacoco.agent (embedding dependency)
- **Filter safety:** Null-check after every `next()` call in bytecode matchers
- **Version tracking:** Current branch may have custom version in pom.xml files
