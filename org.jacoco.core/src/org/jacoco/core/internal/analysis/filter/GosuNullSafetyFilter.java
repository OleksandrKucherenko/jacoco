/*******************************************************************************
 * Copyright (c) 2009, 2025 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Original GosuNullSafetyFilter implementation
 *
 *******************************************************************************/
package org.jacoco.core.internal.analysis.filter;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Filters out Gosu compiler-generated null-safety checks.
 *
 * <p>
 * Gosu generates null-safety patterns for null-safe navigation and defensive
 * null checks. This filter identifies and excludes these compiler-generated
 * branches from coverage analysis.
 */
final class GosuNullSafetyFilter implements IFilter {

	public void filter(final MethodNode methodNode,
			final IFilterContext context, final IFilterOutput output) {
		final Matcher matcher = new Matcher();
		for (final AbstractInsnNode i : methodNode.instructions) {
			matcher.match(i, output);
		}
	}

	private static class Matcher extends AbstractMatcher {

		public void match(final AbstractInsnNode start,
				final IFilterOutput output) {
			if (start.getOpcode() != org.objectweb.asm.Opcodes.ALOAD) {
				return;
			}
			cursor = start;
			final VarInsnNode var = (VarInsnNode) start;

			// Try to match Gosu null-safety patterns
			if (matchNullSafeNavigation(var, output)) {
				return;
			}

			if (matchDefensiveNullCheck(var, output)) {
				return;
			}

			if (matchSimplifiedNullSafe(var, output)) {
				return;
			}

			if (matchBooleanNullSafe(var, output)) {
				return;
			}

			if (matchArrayNullSafe(var, output)) {
				return;
			}
		}

		private boolean matchNullSafeNavigation(final VarInsnNode var,
				final IFilterOutput output) {
			// Pattern: aload X -> ifnonnull labelA -> aconst_null -> checkcast
			// -> goto labelB
			// labelA: aload X -> invokevirtual/invokeinterface Type.method()

			// Match ifnonnull
			nextIs(org.objectweb.asm.Opcodes.IFNONNULL);
			if (cursor == null) {
				return false;
			}
			final JumpInsnNode ifnonnull = (JumpInsnNode) cursor;

			// Match aconst_null -> checkcast
			nextIs(org.objectweb.asm.Opcodes.ACONST_NULL);
			if (cursor == null) {
				return false;
			}

			nextIs(org.objectweb.asm.Opcodes.CHECKCAST);
			if (cursor == null) {
				return false;
			}

			// Match goto to end
			nextIs(org.objectweb.asm.Opcodes.GOTO);
			if (cursor == null) {
				return false;
			}

			// Verify label is not null before using it
			if (ifnonnull.label == null) {
				return false;
			}

			// Verify that the label comes next (if not, pattern doesn't match)
			next();
			if (cursor == null || cursor != ifnonnull.label) {
				return false;
			}

			// Pattern matched - ignore the null-safety check
			output.ignore(var, ifnonnull);
			output.ignore(ifnonnull.label, cursor);
			return true;
		}

		private boolean matchDefensiveNullCheck(final VarInsnNode var,
				final IFilterOutput output) {
			// Pattern: aload X -> ifnonnull label -> new NPE -> dup -> init ->
			// athrow

			// Match ifnonnull
			nextIs(org.objectweb.asm.Opcodes.IFNONNULL);
			if (cursor == null) {
				return false;
			}
			final JumpInsnNode ifnonnull = (JumpInsnNode) cursor;
			final AbstractInsnNode successLabel = ifnonnull.label;

			// Verify label is not null
			if (successLabel == null) {
				return false;
			}

			// Look for NPE creation pattern
			nextIsType(org.objectweb.asm.Opcodes.NEW,
					"java/lang/NullPointerException");
			if (cursor == null) {
				return false;
			}

			nextIs(org.objectweb.asm.Opcodes.DUP);
			if (cursor == null) {
				return false;
			}

			nextIsInvoke(org.objectweb.asm.Opcodes.INVOKESPECIAL,
					"java/lang/NullPointerException", "<init>", "()V");
			if (cursor == null) {
				return false;
			}

			nextIs(org.objectweb.asm.Opcodes.ATHROW);
			if (cursor == null) {
				return false;
			}

			// Next should be success label
			next();
			if (cursor == null || cursor != successLabel) {
				return false;
			}

			// Pattern matched - ignore the null-safety check
			output.ignore(var, ifnonnull);
			output.ignore(ifnonnull.label, successLabel);
			return true;
		}

		private boolean matchSimplifiedNullSafe(final VarInsnNode var,
				final IFilterOutput output) {
			// Pattern: aload X -> ifnonnull label -> aconst_null -> areturn

			// Match ifnonnull
			nextIs(org.objectweb.asm.Opcodes.IFNONNULL);
			if (cursor == null) {
				return false;
			}
			final JumpInsnNode ifnonnull = (JumpInsnNode) cursor;
			final AbstractInsnNode successLabel = ifnonnull.label;

			// Verify label is not null
			if (successLabel == null) {
				return false;
			}

			// Match aconst_null -> areturn
			nextIs(org.objectweb.asm.Opcodes.ACONST_NULL);
			if (cursor == null) {
				return false;
			}

			nextIs(org.objectweb.asm.Opcodes.ARETURN);
			if (cursor == null) {
				return false;
			}

			// Next should be success label
			next();
			if (cursor == null || cursor != successLabel) {
				return false;
			}

			// Pattern matched - ignore the null-safety check
			output.ignore(var, ifnonnull);
			output.ignore(ifnonnull.label, successLabel);
			return true;
		}

		private boolean matchBooleanNullSafe(final VarInsnNode var,
				final IFilterOutput output) {
			// Pattern: aload X -> ifnonnull label -> iconst_0/iconst_1 -> goto

			// Match ifnonnull
			nextIs(org.objectweb.asm.Opcodes.IFNONNULL);
			if (cursor == null) {
				return false;
			}
			final JumpInsnNode ifnonnull = (JumpInsnNode) cursor;

			// Match iconst_0 or iconst_1
			next();
			if (cursor == null || (cursor
					.getOpcode() != org.objectweb.asm.Opcodes.ICONST_0
					&& cursor
							.getOpcode() != org.objectweb.asm.Opcodes.ICONST_1)) {
				return false;
			}

			// Match goto
			nextIs(org.objectweb.asm.Opcodes.GOTO);
			if (cursor == null) {
				return false;
			}

			// Verify label is not null before using it
			if (ifnonnull.label == null) {
				return false;
			}

			// Verify that the label comes next (if not, pattern doesn't match)
			next();
			if (cursor == null || cursor != ifnonnull.label) {
				return false;
			}

			// Pattern matched - ignore the null-safety check
			output.ignore(var, ifnonnull);
			output.ignore(ifnonnull.label, cursor);
			return true;
		}

		private boolean matchArrayNullSafe(final VarInsnNode var,
				final IFilterOutput output) {
			// Pattern: aload X -> ifnonnull label -> iconst_0/anewarray ->
			// checkcast -> goto

			// Match ifnonnull
			nextIs(org.objectweb.asm.Opcodes.IFNONNULL);
			if (cursor == null) {
				return false;
			}
			final JumpInsnNode ifnonnull = (JumpInsnNode) cursor;

			// Match iconst_0 or anewarray
			next();
			if (cursor == null) {
				return false;
			}
			int arrayOp = cursor.getOpcode();
			if (arrayOp != org.objectweb.asm.Opcodes.ICONST_0
					&& arrayOp != org.objectweb.asm.Opcodes.ANEWARRAY) {
				return false;
			}

			// Optional checkcast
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

			// Match goto
			if (cursor.getOpcode() != org.objectweb.asm.Opcodes.GOTO) {
				return false;
			}

			// Verify label is not null before using it
			if (ifnonnull.label == null) {
				return false;
			}

			// Verify that the label comes next (if not, pattern doesn't match)
			next();
			if (cursor == null || cursor != ifnonnull.label) {
				return false;
			}

			// Pattern matched - ignore the null-safety check
			output.ignore(var, ifnonnull);
			output.ignore(ifnonnull.label, cursor);
			return true;
		}
	}
}
