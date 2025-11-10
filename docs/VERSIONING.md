# JaCoCo Custom Version Management

## Overview

This project uses a custom versioning system to build JaCoCo with Gosu null-safety filter support.

## Current Version

**Active Version:** `0.8.14-SNAPSHOT+gosu.1`

## Version Management Options

### Option 1: Direct POM Modification (Current Method)

1. **Root POM** (`pom.xml`): Set the project version
   ```xml
   <version>0.8.14-SNAPSHOT+gosu.1</version>
   ```

2. **Build POM** (`org.jacoco.build/pom.xml`): Mirror the version
   ```xml
   <version>0.8.14-SNAPSHOT+gosu.1</version>
   ```

3. **Module POMs**: Update parent version references
   ```xml
   <parent>
     <groupId>org.jacoco</groupId>
     <artifactId>org.jacoco.build</artifactId>
     <version>0.8.14-SNAPSHOT+gosu.1</version>
     <relativePath>../org.jacoco.build</relativePath>
   </parent>
   ```

### Option 2: Properties-Based Version Management (Recommended)

1. **Create `version.properties`:**
   ```properties
   version=0.8.14-SNAPSHOT+gosu.1
   build.qualifier=${maven.build.timestamp}
   ```

2. **Use Maven Properties Plugin** to load the version:
   ```xml
   <plugin>
     <groupId>org.codehaus.mojo</groupId>
     <artifactId>properties-maven-plugin</artifactId>
     <version>1.0.0</version>
     <executions>
       <execution>
         <phase>initialize</phase>
         <goals>
           <goal>read-project-properties</goal>
         </goals>
         <configuration>
           <files>
             <file>version.properties</file>
           </files>
         </configuration>
       </execution>
     </executions>
   </plugin>
   ```

### Option 3: Maven Profile Version Override

Use the existing custom version profile:
```bash
mvn clean install -Pcustom-version -Dcustom.version=0.8.14-SNAPSHOT+gosu.1
```

### Option 4: Command Line Version Override

```bash
mvn clean install -Drevision=0.8.14-SNAPSHOT+gosu.1
```

## Building Custom Versions

### Quick Build (Core Modules Only)
```bash
./mvnw clean install -f org.jacoco.build -DskipTests -Dmaven.javadoc.skip=true
```

### Full Build
```bash
./mvnw clean install -f org.jacoco.build
```

### With Custom Version
```bash
./mvnw clean install -f org.jacoco.build -Dcustom.version=0.8.14-CUSTOM-BUILD
```

## Distribution

The built artifacts will be available in:
- **Local Maven Repository:** `~/.m2/repository/org/jacoco/`
- **Project Distribution:** `jacoco-gosu-distribution/`

Each JAR will be named with the custom version:
- `org.jacoco.core-0.8.14-SNAPSHOT+gosu.1.jar`
- `org.jacoco.agent-0.8.14-SNAPSHOT+gosu.1.jar`
- etc.

## Integration

### Maven Dependencies
```xml
<dependency>
    <groupId>org.jacoco</groupId>
    <artifactId>org.jacoco.core</artifactId>
    <version>0.8.14-SNAPSHOT+gosu.1</version>
</dependency>
```

### Java Agent
```bash
java -javaagent:org.jacoco.agent-0.8.14-SNAPSHOT+gosu.1-runtime.jar ...
```

## Version Components

- **Base Version:** `0.8.14` (JaCoCo version)
- **Qualifier:** `SNAPSHOT+gosu.1` (custom build identifier)
- **Build Timestamp:** `${maven.build.timestamp}` (for reproducible builds)