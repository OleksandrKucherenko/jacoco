#!/usr/bin/env bash

# GIVEN: Master distribution builder script
# This script orchestrates the creation of both binary and Maven repository distributions
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║   JaCoCo Gosu Custom Distribution Builder                      ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# WHEN: Building binary distribution
echo "▶ Step 1/2: Creating Binary Distribution..."
echo "─────────────────────────────────────────────────────────────────"
"${SCRIPT_DIR}/create-binary-distribution.sh"

echo ""
echo "▶ Step 2/2: Creating Maven Repository Distribution..."
echo "─────────────────────────────────────────────────────────────────"
"${SCRIPT_DIR}/create-maven-repo-distribution.sh"

# THEN: Providing final summary
echo ""
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║   Distribution Creation Complete                               ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""
echo "📦 Created Distributions:"
echo ""

# AND: Listing all created ZIP files with details
cd "${SCRIPT_DIR}"
for zip_file in jacoco-gosu-*.zip; do
    if [ -f "${zip_file}" ]; then
        FILE_SIZE=$(du -h "${zip_file}" | cut -f1)
        FILE_COUNT=$(unzip -l "${zip_file}" | tail -1 | awk '{print $2}')
        
        echo "  📁 ${zip_file}"
        echo "     Size: ${FILE_SIZE}"
        echo "     Files: ${FILE_COUNT}"
        echo "     Path: ${SCRIPT_DIR}/${zip_file}"
        echo ""
    fi
done

# THEN: Providing usage instructions
echo "📖 Quick Usage Guide:"
echo ""
echo "  Binary Distribution:"
echo "    unzip jacoco-gosu-*.zip"
echo "    # Contains: lib/, doc/, coverage/"
echo ""
echo "  Maven Repository Distribution:"
echo "    cd ~/.m2 && unzip -o ${SCRIPT_DIR}/jacoco-gosu-maven-repo-*.zip"
echo "    # Overlays JaCoCo artifacts into your Maven repository"
echo ""
echo "For detailed documentation, see: ${SCRIPT_DIR}/README.md"
