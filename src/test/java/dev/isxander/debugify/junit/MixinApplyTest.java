/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.junit;

import dev.isxander.debugify.error.DebugifyErrorHandler;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.fail;

/// Applies every mixin up front, so a broken fix fails the build instead of the first time
/// its target class loads in game.
///
/// fabric-loader-junit runs the tests with Debugify's mixin configs loaded, and the test task
/// force-enables every fix regardless of config or OS. The audit loads every target, so a
/// missing method, wrong descriptor or missing shadow is caught here. Debugify's error handler
/// downgrades some failures to warnings so one broken fix can't crash the game, so the failures
/// it recorded are checked too. It does not check behaviour.
class MixinApplyTest {
	@Test
	void allMixinsApply() {
		MixinEnvironment.getCurrentEnvironment().audit();

		var errored = DebugifyErrorHandler.getErroredFixes();
		if (!errored.isEmpty()) {
			fail(errored.size() + " mixin(s) failed to apply:\n" + errored.stream()
					.map(e -> "  " + e.fix().bugId() + " (" + e.mixinInfo().getClassName() + ", " + e.errorStage() + "): " + e.throwable())
					.sorted()
					.collect(Collectors.joining("\n")));
		}
	}
}
