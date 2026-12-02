/*
 * Copyright (C) 2026 The Debugify Contributors
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package dev.isxander.debugify.client.fixes.mc207091;

import dev.isxander.debugify.Debugify;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;

public final class ScreenshotCompression {
	private ScreenshotCompression() {}

	public static void compress(File screenshot) {
		if (screenshot == null || !screenshot.isFile() || !screenshot.getName().endsWith(".png")) {
			return;
		}

		File parent = screenshot.getParentFile();
		if (parent == null || !"screenshots".equals(parent.getName())) {
			return;
		}

		Path original = screenshot.toPath();
		Path compressed = null;
		try {
			long originalSize = Files.size(original);
			BufferedImage image = ImageIO.read(screenshot);
			if (image == null) {
				return;
			}

			Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("PNG");
			if (!writers.hasNext()) {
				return;
			}

			ImageWriter writer = writers.next();
			try {
				compressed = Files.createTempFile(parent.toPath(), "debugify-screenshot-", ".png");
				try (ImageOutputStream output = ImageIO.createImageOutputStream(compressed.toFile())) {
					if (output == null) {
						throw new IOException("Could not create screenshot compression output stream");
					}

					writer.setOutput(output);
					ImageWriteParam parameters = writer.getDefaultWriteParam();
					if (parameters.canWriteCompressed()) {
						parameters.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
						String[] compressionTypes = parameters.getCompressionTypes();
						if (compressionTypes != null && compressionTypes.length > 0) {
							parameters.setCompressionType(compressionTypes[0]);
						}
						parameters.setCompressionQuality(0.0F);
					}

					writer.write(null, new IIOImage(image, null, null), parameters);
				}
			} finally {
				writer.dispose();
			}

			if (Files.size(compressed) < originalSize) {
				try {
					Files.move(compressed, original, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
				} catch (AtomicMoveNotSupportedException ignored) {
					Files.move(compressed, original, StandardCopyOption.REPLACE_EXISTING);
				}
				compressed = null;
			}
		} catch (IOException | RuntimeException exception) {
			Debugify.LOGGER.warn("Failed to compress screenshot {}", screenshot, exception);
		} finally {
			if (compressed != null) {
				try {
					Files.deleteIfExists(compressed);
				} catch (IOException exception) {
					Debugify.LOGGER.warn("Failed to remove temporary screenshot file {}", compressed, exception);
				}
			}
		}
	}
}
