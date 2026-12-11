/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.mixinplugin;

public class DebugifyDebugFlags {
	public static final boolean FORCE_LINUX_FIXES = boolProp("debugify.forceLinuxFixes");
	public static final boolean FORCE_WINDOWS_FIXES = boolProp("debugify.forceWindowsFixes");
	public static final boolean FORCE_MACOS_FIXES = boolProp("debugify.forceMacFixes");
	/// Applies every fix regardless of config, so tests can check that all mixins apply.
	public static final boolean FORCE_ALL_FIXES = boolProp("debugify.forceAllFixes");

	private static boolean boolProp(String property) {
		return Boolean.parseBoolean(System.getProperty(property));
	}
}
