# JaCoCo Gosu Distribution - Complete Index

## 📚 Documentation Overview

| Document | Purpose | Audience |
|----------|---------|----------|
| **INDEX.md** (this file) | Central navigation and overview | Everyone |
| **QUICKSTART.md** | Get started quickly with distributions | Users |
| **README.md** | Detailed usage and script documentation | Users & Developers |
| **BUILD_SYSTEM_ANALYSIS.md** | Deep technical analysis of build system | Developers & CI/CD Engineers |

## 🎯 Quick Start

### For Users Who Want Distributions

```bash
# Step 1: Build JaCoCo (if not already done)
cd /mnt/c/GIT/jacoco
./mvnw clean install

# Step 2: Create distributions
cd jacoco-gosu-distribution
./create-all-distributions.sh

# Step 3: Use the distributions (see QUICKSTART.md)
```

### For Developers Who Want to Understand the Build

1. Read **BUILD_SYSTEM_ANALYSIS.md** for CI/CD pipeline details
2. Examine Maven POM files referenced in the analysis
3. Review GitHub Actions and Azure Pipelines configurations

## 📦 What Gets Created

### Binary Distribution
**File:** `jacoco-gosu-0.8.14.202511110117.zip` (~4.2 MB)

**Structure:**
```
├── lib/                      # All JaCoCo JAR files
│   ├── jacocoagent.jar      # Runtime agent (310 KB)
│   ├── jacococli.jar        # CLI tool (619 KB)
│   ├── jacocoant.jar        # Ant tasks (846 KB)
│   └── org.jacoco.*.jar     # Individual modules
├── doc/                      # Documentation
│   ├── api/                  # Javadoc
│   ├── examples/             # Code examples
│   └── *.html                # User documentation
├── coverage/                 # JaCoCo's own coverage reports
└── test/                     # Test reports
```

**Use Cases:**
- Standalone JaCoCo installation
- CI/CD environments
- Manual instrumentation
- Ant-based projects

### Maven Repository Distribution
**File:** `jacoco-gosu-maven-repo-0.8.14-SNAPSHOT+gosu.1.zip` (~3.9 MB, 42 files)

**Includes 7 packages:**
- **5 runtime:** core, report, agent, ant, cli
- **2 parent POMs:** org.jacoco.build, root (required for Maven/Gradle dependency resolution)

**Structure:**
```
repository/
└── org/
    └── jacoco/
        ├── org.jacoco.core/
        │   └── 0.8.14-SNAPSHOT+gosu.1/
        │       ├── *.jar           # Binary
        │       ├── *-sources.jar   # Source code
        │       ├── *-javadoc.jar   # API docs
        │       └── *.pom           # Maven metadata
        ├── org.jacoco.report/
        ├── org.jacoco.agent/
        ├── org.jacoco.agent.rt/
        ├── org.jacoco.ant/
        ├── org.jacoco.cli/
        ├── jacoco-maven-plugin/
        └── ... (all modules)
```

**Use Cases:**
- Maven projects requiring custom JaCoCo
- Local Maven repository overlay
- Corporate artifact repository seeding
- Air-gapped development environments

## 🔧 Available Scripts

| Script | Purpose | Output |
|--------|---------|--------|
| `create-all-distributions.sh` | Master script - creates both distributions | Both ZIPs |
| `create-binary-distribution.sh` | Binary distribution only | Binary ZIP |
| `create-maven-repo-distribution.sh` | Maven repository only | Maven repo ZIP |

**All scripts:**
- Follow TDD principles (GIVEN/WHEN/THEN structure)
- Include error handling and validation
- Provide progress indicators
- Display summaries with usage instructions

## 📖 Documentation Deep Dive

### QUICKSTART.md
**Topics:**
- Prerequisites and setup
- Creating distributions (3 methods)
- Using binary distribution
- Using Maven repository distribution
- Verification steps
- Troubleshooting

**Best For:** New users who want to get started immediately

### README.md
**Topics:**
- Distribution types explained
- Detailed script usage
- Build system analysis summary
- CI/CD pipeline overview
- Key build artifacts table
- Script implementation details

**Best For:** Regular users and script maintainers

### BUILD_SYSTEM_ANALYSIS.md
**Topics:**
- Maven multi-module architecture
- Version qualification process
- Distribution assembly mechanism
- OSGi bundle configuration
- GitHub Actions workflow
- Azure Pipelines setup
- Build phases breakdown
- Bytecode compatibility strategy
- Maven plugin inventory
- Quality assurance processes
- Release process

**Best For:** Developers, DevOps engineers, and build system maintainers

## 🔍 Build System Key Points

### Version Information
- **Base Version:** `0.8.14-SNAPSHOT+gosu.1`
- **Qualified Version:** `0.8.14.202511110117`
- **Qualifier Format:** Timestamp (`yyyyMMddhhmm`)
- **Custom Suffix:** `+gosu.1` (indicates Gosu modifications)

### Build Flow
```
1. mvn validate    → Parse version, check licenses
2. mvn compile     → Build all modules
3. mvn test        → Run unit tests
4. mvn package     → Create JARs + distribution ZIP
5. mvn verify      → Validate distribution
6. mvn install     → Install to ~/.m2/repository
```

### Key Technologies
- **Build Tool:** Maven 3.9.11+
- **Build JDK:** Java 17+
- **Target Bytecode:** Java 1.5 (for maximum compatibility)
- **OSGi:** Felix Maven Bundle Plugin
- **Assembly:** Maven Assembly Plugin
- **Shading:** Maven Shade Plugin (for nodeps JARs)

## 🎓 Learning Path

### For End Users
1. Read **QUICKSTART.md**
2. Run `./create-all-distributions.sh`
3. Use the distributions in your projects

### For Integration Engineers
1. Start with **QUICKSTART.md**
2. Review **README.md** for distribution details
3. Study **BUILD_SYSTEM_ANALYSIS.md** section on CI/CD

### For Build Engineers
1. Read **BUILD_SYSTEM_ANALYSIS.md** completely
2. Examine Maven POM files: `org.jacoco.build/pom.xml`, `jacoco/pom.xml`
3. Review `jacoco/assembly.xml`
4. Study CI configurations: `.github/workflows/ci.yml`, `.azure-pipelines/azure-pipelines.yml`

### For Contributors
1. Understand version strategy (BUILD_SYSTEM_ANALYSIS.md)
2. Review quality processes (spotless, tests, coverage)
3. Study the scripts for distribution creation patterns
4. Follow TDD principles with GIVEN/WHEN/THEN structure

## 🌐 External Resources

- **Official JaCoCo:** https://www.jacoco.org/
- **GitHub Repository:** https://github.com/jacoco/jacoco
- **Maven Central:** https://central.sonatype.com/artifact/org.jacoco/jacoco
- **Eclipse Public License 2.0:** https://www.eclipse.org/legal/epl-2.0/

## ✅ Verification Checklist

Before using distributions:
- [ ] Maven build completed successfully (`mvn install`)
- [ ] Distribution ZIP exists in `jacoco/target/`
- [ ] Artifacts installed in `~/.m2/repository/org/jacoco/`
- [ ] Both distribution ZIPs created successfully
- [ ] Archives pass integrity check (`unzip -t`)

## 🆘 Getting Help

**Problem:** Scripts fail with "No distribution ZIP found"
- **Solution:** Run `./mvnw clean install` from project root

**Problem:** Maven can't find custom version
- **Solution:** Check `~/.m2/repository/org/jacoco/` for artifacts

**Problem:** Binary distribution doesn't work
- **Solution:** Ensure Java 1.5+ is available on target system

**Problem:** Need to modify distribution contents
- **Solution:** Edit `jacoco/assembly.xml` and rebuild

## 📊 File Sizes Reference

| File | Size | Contains |
|------|------|----------|
| Binary Distribution | ~4.2 MB | JARs, docs, coverage |
| Maven Repo Distribution | ~3.9 MB | JARs, sources, javadoc, POMs (7 packages: 5 runtime + 2 parent POMs) |
| Combined | ~8.1 MB | Complete custom distribution |

## 🔄 Update Workflow

When JaCoCo source is modified:
1. Rebuild: `./mvnw clean install`
2. Recreate distributions: `./create-all-distributions.sh`
3. Version changes automatically based on timestamp
4. Both distributions reflect latest changes

## 📝 Version History

- **0.8.14-SNAPSHOT+gosu.1** - Custom Gosu modifications
- **Timestamp Qualifier** - Automatically generated per build
- **Distribution Created** - 2025-11-11

## 💡 Best Practices

1. **Always rebuild before distributing:** `mvn clean install`
2. **Verify archives:** Use `unzip -t` to check integrity
3. **Document modifications:** Update version suffix meaningfully
4. **Test distributions:** Extract and verify JARs work
5. **Keep documentation updated:** Maintain these docs with changes

---

**Created:** 2025-11-11  
**JaCoCo Version:** 0.8.14-SNAPSHOT+gosu.1  
**Build System:** Maven 3.9.11+  
**Target Compatibility:** Java 1.5+
