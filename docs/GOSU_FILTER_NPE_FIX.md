# GosuNullSafetyFilter NPE Bug Fix

## Issue Summary

**Error:** `Cannot invoke "org.objectweb.asm.tree.AbstractInsnNode.getNext()" because "i" is null`

**Root Cause:** The `GosuNullSafetyFilter` had unsafe instruction traversal logic that didn't properly handle null cursors when reaching method ends, encountering irregular Gosu bytecode patterns, or processing malformed instruction sequences.

## Fixed Methods

### 1. `matchArrayNullSafe()` - Primary Bug

**Location:** Line 245-254

**Issue:** After calling `next()` to check for optional `CHECKCAST`, the code didn't verify cursor was non-null before:
1. Checking `cursor.getOpcode()` 
2. Calling `next()` again inside the CHECKCAST branch
3. Using cursor in `output.ignore()` calls

**Fix:**
```java
// Before (BUGGY):
next();
if (cursor != null && cursor.getOpcode() == org.objectweb.asm.Opcodes.CHECKCAST) {
    next();  // Could set cursor to null
}
// Then immediately: cursor.getOpcode() - NPE!

// After (FIXED):
next();
if (cursor == null) {
    return false;
}
if (cursor.getOpcode() == org.objectweb.asm.Opcodes.CHECKCAST) {
    next();
    if (cursor == null) {
        return false;
    }
}
```

### 2. `matchDefensiveNullCheck()` - Secondary Issue

**Location:** Line 143-145

**Issue:** After `next()` call at line 143, compared `cursor != successLabel` without checking if cursor was null first.

**Fix:**
```java
// Before:
next();
if (cursor != successLabel) {
    return false;
}

// After:
next();
if (cursor == null || cursor != successLabel) {
    return false;
}
```

### 3. `matchSimplifiedNullSafe()` - Secondary Issue

**Location:** Line 178-180

**Issue:** Same as matchDefensiveNullCheck - missing null check before comparison.

**Fix:**
```java
// Before:
next();
if (cursor != successLabel) {
    return false;
}

// After:
next();
if (cursor == null || cursor != successLabel) {
    return false;
}
```

## Why These Bugs Occurred

1. **Gosu Bytecode Variability:** Gosu compiler generates irregular patterns:
   - Optional instructions (e.g., `CHECKCAST` may or may not be present)
   - Variable-length null-safety sequences
   - Simplified patterns at method boundaries

2. **Edge Cases in Instruction Lists:**
   - Methods ending with labels/frames after actual opcodes
   - `AbstractMatcher.skipNonOpcodes()` can return null when only LABEL/FRAME/LINE nodes remain
   - Malformed or optimized bytecode with unexpected instruction sequences

3. **Cascading Failures:**
   - One unchecked `next()` call leads to null cursor
   - Subsequent `cursor.getOpcode()` or `cursor.getNext()` calls throw NPE
   - Error propagates to `JacocoReportAction` during coverage report generation

## Testing Strategy

### Unit Test Cases to Add

Create tests in `GosuNullSafetyFilterTest.java`:

```java
@Test
public void should_handle_method_end_after_null_check() {
    // Test pattern ending at method boundary
}

@Test
public void should_handle_missing_optional_checkcast() {
    // Test array pattern without CHECKCAST
}

@Test  
public void should_handle_labels_after_null_pattern() {
    // Test with LABEL/FRAME nodes after pattern
}

@Test
public void should_not_crash_on_incomplete_patterns() {
    // Test partial patterns that don't match
}
```

### Integration Testing

After rebuilding:

```bash
# 1. Rebuild JaCoCo
cd /mnt/c/GIT/jacoco
./mvnw clean install

# 2. Recreate distributions
cd jacoco-gosu-distribution
./create-all-distributions.sh

# 3. Install to local Maven repo
cd ~/.m2
unzip -o /mnt/c/GIT/jacoco/jacoco-gosu-distribution/jacoco-gosu-maven-repo-*.zip

# 4. Test in Gradle project
cd <your-gosu-project>
./gradlew clean test jacocoTestReport --info
```

## Verification Commands

```bash
# Check no NPE in logs
grep -i "NullPointerException" build/reports/tests/test/index.html

# Verify report generated
ls -lh build/reports/jacoco/test/html/index.html

# Check coverage data collected
grep -c "class name=" build/reports/jacoco/test/jacocoTestReport.xml
```

## Dependencies Status

✅ **Dependencies are CORRECT** - The NPE was not a dependency issue:
- Custom JaCoCo 0.8.14-SNAPSHOT+gosu.1 resolves from mavenLocal()
- All transitive deps present: ASM 9.9, asm-commons, asm-tree, ByteBuddy
- No remote fallbacks needed
- Issue was purely in filter traversal logic

## Files Modified

- `/mnt/c/GIT/jacoco/org.jacoco.core/src/org/jacoco/core/internal/analysis/filter/GosuNullSafetyFilter.java`
  - Line 246-253: Added null checks in `matchArrayNullSafe()`
  - Line 144: Added null check in `matchDefensiveNullCheck()`
  - Line 179: Added null check in `matchSimplifiedNullSafe()`

## Next Steps

1. ✅ Rebuild JaCoCo with fixes
2. ✅ Recreate distribution archives
3. ✅ Update local Maven repository
4. ✅ Test with Gosu project
5. ⏭️ Add unit tests for edge cases
6. ⏭️ Consider adding defensive programming to other filter matchers

---

**Date:** 2025-11-11  
**JaCoCo Version:** 0.8.14-SNAPSHOT+gosu.1  
**Fix Type:** Null Safety / Defensive Programming
