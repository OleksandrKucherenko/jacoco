#!/usr/bin/env bash
set -euo pipefail

# GIVEN: Script configuration and version detection
# This script creates a binary distribution ZIP from the locally built JaCoCo artifacts
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
JACOCO_TARGET_DIR="${PROJECT_ROOT}/jacoco/target"
OUTPUT_DIR="${SCRIPT_DIR}"

echo "=== JaCoCo Binary Distribution Builder ==="
echo "Project root: ${PROJECT_ROOT}"
echo "Output directory: ${OUTPUT_DIR}"

# WHEN: Checking if distribution ZIP exists
if [ ! -d "${JACOCO_TARGET_DIR}" ]; then
    echo "ERROR: jacoco/target directory not found. Did you run 'mvn install'?"
    exit 1
fi

DISTRIBUTION_ZIP=$(find "${JACOCO_TARGET_DIR}" -name "jacoco-*.zip" -type f | head -n 1)

if [ -z "${DISTRIBUTION_ZIP}" ]; then
    echo "ERROR: No distribution ZIP found in ${JACOCO_TARGET_DIR}"
    echo "Please run: mvn clean install"
    exit 1
fi

# AND: Extracting version from ZIP filename
ZIP_BASENAME=$(basename "${DISTRIBUTION_ZIP}")
VERSION=$(echo "${ZIP_BASENAME}" | sed 's/jacoco-\(.*\)\.zip/\1/')

echo "Found distribution: ${ZIP_BASENAME}"
echo "Version: ${VERSION}"

# THEN: Copying distribution to output directory
OUTPUT_ZIP="${OUTPUT_DIR}/jacoco-gosu-${VERSION}.zip"

echo ""
echo "=== Creating Binary Distribution ==="
cp "${DISTRIBUTION_ZIP}" "${OUTPUT_ZIP}"

echo "✓ Binary distribution created: ${OUTPUT_ZIP}"
echo ""
echo "=== Distribution Contents ==="
unzip -l "${OUTPUT_ZIP}" | grep -E "lib/|doc/|coverage/" | head -20
echo "..."
echo ""
echo "=== Summary ==="
FILE_SIZE=$(du -h "${OUTPUT_ZIP}" | cut -f1)
echo "Distribution size: ${FILE_SIZE}"
echo "Location: ${OUTPUT_ZIP}"
echo ""
echo "To extract: unzip ${OUTPUT_ZIP}"
