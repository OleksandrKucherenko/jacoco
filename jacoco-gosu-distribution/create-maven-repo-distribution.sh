#!/usr/bin/env bash
set -euo pipefail

# GIVEN: Script configuration
# This script creates a Maven repository distribution from locally installed artifacts
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUTPUT_DIR="${SCRIPT_DIR}"
MAVEN_LOCAL_REPO="${HOME}/.m2/repository"

echo "=== JaCoCo Maven Repository Distribution Builder ==="
echo "Maven local repository: ${MAVEN_LOCAL_REPO}"
echo "Output directory: ${OUTPUT_DIR}"

# WHEN: Detecting version from POM
if [ ! -f "${PROJECT_ROOT}/pom.xml" ]; then
    echo "ERROR: pom.xml not found at ${PROJECT_ROOT}"
    exit 1
fi

# AND: Extracting version from pom.xml
VERSION=$(grep -A1 "<artifactId>root</artifactId>" "${PROJECT_ROOT}/pom.xml" | grep "<version>" | sed 's/.*<version>\(.*\)<\/version>.*/\1/' | tr -d '[:space:]')

if [ -z "${VERSION}" ]; then
    echo "ERROR: Could not detect version from pom.xml"
    exit 1
fi

echo "Detected version: ${VERSION}"

# AND: Checking if artifacts exist in Maven repository
JACOCO_REPO_DIR="${MAVEN_LOCAL_REPO}/org/jacoco"
if [ ! -d "${JACOCO_REPO_DIR}" ]; then
    echo "ERROR: JaCoCo artifacts not found in Maven repository"
    echo "Please run: mvn clean install"
    exit 1
fi

# THEN: Creating temporary directory for repository structure
TEMP_DIR=$(mktemp -d)
REPO_STAGING_DIR="${TEMP_DIR}/repository/org/jacoco"
mkdir -p "${REPO_STAGING_DIR}"

echo ""
echo "=== Collecting Artifacts ==="

# AND: List of core runtime artifacts to include
# These are the essential JaCoCo runtime packages
MAIN_ARTIFACTS=(
    "org.jacoco.core"         # Core coverage engine
    "org.jacoco.report"       # Report generation
    "org.jacoco.agent"        # Java agent API
    "org.jacoco.ant"          # Ant tasks
    "org.jacoco.cli"          # Command-line tools
    "org.jacoco.build"        # Parent POM (dependency management) - REQUIRED for POM resolution
    "root"                    # Root parent POM - REQUIRED for org.jacoco.build parent resolution
)

# Note: Parent POMs are essential for Maven/Gradle dependency resolution
# The POM hierarchy is: root -> org.jacoco.build -> [runtime modules]
# Official releases flatten POMs, but local builds preserve parent references
#
# Excluded from distribution:
# - jacoco (distribution POM only)
# - jacoco-maven-plugin (tooling, not runtime deployment)

ALL_ARTIFACTS=("${MAIN_ARTIFACTS[@]}")

# AND: Copying artifacts for the current version
for artifact in "${ALL_ARTIFACTS[@]}"; do
    SOURCE_DIR="${JACOCO_REPO_DIR}/${artifact}/${VERSION}"
    
    if [ -d "${SOURCE_DIR}" ]; then
        DEST_DIR="${REPO_STAGING_DIR}/${artifact}/${VERSION}"
        mkdir -p "${DEST_DIR}"
        
        # Copy all files (JAR, POM, sources, javadoc) excluding Maven internal metadata
        # Excluded: _remote.repositories, *.lastUpdated, maven-metadata-local.xml, resolver-status.properties
        find "${SOURCE_DIR}" -type f \
            ! -name "_remote.repositories" \
            ! -name "*.lastUpdated" \
            ! -name "maven-metadata-local.xml" \
            ! -name "resolver-status.properties" \
            -exec cp {} "${DEST_DIR}/" \; 2>/dev/null || true
        
        # Count files copied
        FILE_COUNT=$(find "${DEST_DIR}" -type f | wc -l)
        echo "  ✓ ${artifact}: ${FILE_COUNT} files"
    else
        echo "  ⚠ ${artifact}: not found (may not be built)"
    fi
done

# THEN: Creating ZIP archive
OUTPUT_ZIP="${OUTPUT_DIR}/jacoco-gosu-maven-repo-${VERSION}.zip"
echo ""
echo "=== Creating Maven Repository ZIP ==="

cd "${TEMP_DIR}"
zip -r -q "${OUTPUT_ZIP}" repository/

# AND: Cleaning up temporary directory
rm -rf "${TEMP_DIR}"

echo "✓ Maven repository distribution created"
echo ""
echo "=== Archive Contents Preview ==="
unzip -l "${OUTPUT_ZIP}" | head -30
echo "..."
echo ""
echo "=== Summary ==="
FILE_SIZE=$(du -h "${OUTPUT_ZIP}" | cut -f1)
TOTAL_FILES=$(unzip -l "${OUTPUT_ZIP}" | tail -1 | awk '{print $2}')
echo "Distribution size: ${FILE_SIZE}"
echo "Total files: ${TOTAL_FILES}"
echo "Location: ${OUTPUT_ZIP}"
echo ""
echo "=== Usage Instructions ==="
echo "To overlay on existing Maven repository:"
echo "  cd ~/.m2"
echo "  unzip -o ${OUTPUT_ZIP}"
echo ""
echo "To create standalone repository:"
echo "  mkdir my-maven-repo"
echo "  cd my-maven-repo"
echo "  unzip ${OUTPUT_ZIP}"
