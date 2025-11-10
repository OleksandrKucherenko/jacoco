# Quick Start Guide

## Prerequisites

Before creating distributions, ensure JaCoCo has been built and installed:

```bash
cd /mnt/c/GIT/jacoco
./mvnw clean install
```

This will:
- Compile all modules
- Run tests
- Install artifacts to `~/.m2/repository/org/jacoco/`
- Create distribution ZIP in `jacoco/target/jacoco-*.zip`

## Creating Distributions

### Option 1: Create All Distributions (Recommended)

```bash
cd jacoco-gosu-distribution
./create-all-distributions.sh
```

**Output:**
- `jacoco-gosu-<version>.zip` - Binary distribution (~4.2 MB)
- `jacoco-gosu-maven-repo-<version>.zip` - Maven repository (~3.9 MB, 7 packages)

### Option 2: Create Individual Distributions

**Binary Distribution Only:**
```bash
./create-binary-distribution.sh
```

**Maven Repository Only:**
```bash
./create-maven-repo-distribution.sh
```

## Using the Distributions

### Binary Distribution

Extract and use like official JaCoCo releases:

```bash
unzip jacoco-gosu-0.8.14.202511110117.zip -d ~/jacoco-custom
cd ~/jacoco-custom

# Use CLI tool
java -jar lib/jacococli.jar version

# Use with Ant
# Reference lib/jacocoant.jar in your build.xml

# Use as Java agent
java -javaagent:lib/jacocoagent.jar=destfile=jacoco.exec -jar your-app.jar
```

**Distribution Contents:**
```
jacoco-gosu-<version>/
├── lib/                          # JAR files
│   ├── jacocoagent.jar          # Java agent
│   ├── jacococli.jar            # Command-line tool
│   ├── jacocoant.jar            # Ant tasks
│   ├── org.jacoco.core-*.jar    # Core library
│   ├── org.jacoco.report-*.jar  # Report generator
│   ├── org.jacoco.agent-*.jar   # Agent API
│   └── org.jacoco.ant-*.jar     # Ant tasks (with deps)
├── doc/                          # Documentation
│   ├── api/                      # Javadoc
│   └── examples/                 # Example code
├── coverage/                     # JaCoCo's own coverage
└── test/                         # Test reports
```

### Maven Repository Distribution

The Maven repository distribution contains **7 packages** (5 runtime + 2 parent POMs):

**Runtime packages:**
- `org.jacoco.core`, `org.jacoco.report`, `org.jacoco.agent`, `org.jacoco.ant`, `org.jacoco.cli`

**Parent POMs (required for dependency resolution):**
- `org.jacoco.build` - Build configuration parent
- `root` - Top-level parent POM

Each package includes: JAR, POM, sources, and javadoc. Maven internal metadata files are excluded.

Overlay on your existing Maven repository:

```bash
cd ~/.m2
unzip -o /mnt/c/GIT/jacoco/jacoco-gosu-distribution/jacoco-gosu-maven-repo-0.8.14-SNAPSHOT+gosu.1.zip
```

**Or create a standalone repository:**

```bash
mkdir ~/jacoco-custom-repo
cd ~/jacoco-custom-repo
unzip /mnt/c/GIT/jacoco/jacoco-gosu-distribution/jacoco-gosu-maven-repo-0.8.14-SNAPSHOT+gosu.1.zip
```

**Use in Maven projects:**

```xml
<project>
  <!-- Option A: Use from local Maven repo (after overlay) -->
  <dependencies>
    <dependency>
      <groupId>org.jacoco</groupId>
      <artifactId>org.jacoco.core</artifactId>
      <version>0.8.14-SNAPSHOT+gosu.1</version>
    </dependency>
  </dependencies>

  <!-- Option B: Use from standalone repo -->
  <repositories>
    <repository>
      <id>jacoco-custom</id>
      <url>file:///home/developer/jacoco-custom-repo/repository</url>
    </repository>
  </repositories>
</project>
```

**Maven Plugin Usage:**

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <version>0.8.14-SNAPSHOT+gosu.1</version>
      <executions>
        <execution>
          <goals>
            <goal>prepare-agent</goal>
            <goal>report</goal>
          </goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

## Verification

**Check binary distribution:**
```bash
unzip -l jacoco-gosu-0.8.14.202511110117.zip | grep lib/
```

**Check Maven repository:**
```bash
unzip -l jacoco-gosu-maven-repo-0.8.14-SNAPSHOT+gosu.1.zip | grep ".jar"
```

**Test integrity:**
```bash
unzip -t jacoco-gosu-*.zip
```

## Version Information

Your custom build version: `0.8.14-SNAPSHOT+gosu.1`

The `+gosu.1` suffix indicates this is a custom version with Gosu-specific modifications.

**Qualified Bundle Version:** `0.8.14.202511110117`
- Base: `0.8.14`
- Timestamp: `202511110117` (2025-11-11 01:17)

## Troubleshooting

**Error: "No distribution ZIP found"**
```bash
# Solution: Run Maven build first
cd /mnt/c/GIT/jacoco
./mvnw clean install
```

**Error: "JaCoCo artifacts not found in Maven repository"**
```bash
# Solution: Ensure install phase completed
cd /mnt/c/GIT/jacoco
./mvnw install
```

**Maven can't find custom version**
```bash
# Verify installation
ls ~/.m2/repository/org/jacoco/org.jacoco.core/0.8.14-SNAPSHOT+gosu.1/
```

## Documentation

- **README.md** - Overview and usage instructions
- **BUILD_SYSTEM_ANALYSIS.md** - Deep dive into build system and CI/CD
- **QUICKSTART.md** - This file

## Support

For issues with the distribution scripts, check:
1. Maven build completed successfully: `echo $?` should be `0`
2. Target directory exists: `ls jacoco/target/`
3. Maven repository populated: `ls ~/.m2/repository/org/jacoco/`

For issues with JaCoCo itself, refer to:
- Official documentation: https://www.jacoco.org/
- GitHub repository: https://github.com/jacoco/jacoco
