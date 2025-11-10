/*******************************************************************************
 * Copyright (c) 2009, 2025 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Original GosuNullSafetyFilter test implementation
 *
 *******************************************************************************/
package org.jacoco.core.internal.analysis.filter;

import org.junit.jupiter.api.Test;
import org.jacoco.core.internal.analysis.filter.FilterTestBase;

/**
 * Unit tests for {@link GosuNullSafetyFilter}.
 */
class GosuNullSafetyFilterTest extends FilterTestBase {

    private final GosuNullSafetyFilter filter = new GosuNullSafetyFilter();

    @Test
    void shouldFilterNullSafeNavigationPattern() {
        // aload X
        // ifnonnull labelA
        // aconst_null
        // checkcast java/lang/String
        // goto labelB
        // labelA:
        //   aload X
        //   invokevirtual java/lang/String.length()
        // labelB:

        expect("nullSafeNavigation", filter);
    }

    @Test
    void shouldFilterDefensiveNullCheckPattern() {
        // aload X
        // ifnonnull label
        // new java/lang/NullPointerException
        // dup
        // invokespecial java/lang/NullPointerException.<init>()V
        // athrow
        // label:

        expect("defensiveNullCheck", filter);
    }

    @Test
    void shouldFilterSimplifiedNullSafePattern() {
        // aload X
        // ifnonnull label
        // aconst_null
        // areturn

        expect("simplifiedNullSafe", filter);
    }

    @Test
    void shouldFilterBooleanNullSafePattern() {
        // aload X
        // ifnonnull label
        // iconst_0
        // goto end
        // label:
        //   iconst_1
        // end:

        expect("booleanNullSafe", filter);
    }

    @Test
    void shouldFilterArrayNullSafePattern() {
        // aload X
        // ifnonnull label
        // iconst_0
        // anewarray java/lang/String
        // goto end
        // label:
        //   // original array operations
        // end:

        expect("arrayNullSafe", filter);
    }

}