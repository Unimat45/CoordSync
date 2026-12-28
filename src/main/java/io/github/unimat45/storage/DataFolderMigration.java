package io.github.unimat45.storage;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Moves the files saved under an older plugin name into the current data folder.
 *
 * Bukkit names the data folder after the plugin, so renaming the plugin
 * (coordonates-finder -> CoordSync) would otherwise start every server with no saved coordinates.
 */
public final class DataFolderMigration {
	private DataFolderMigration() {
	}

	/**
	 * Moves the content of oldDir into newDir, unless newDir already holds a data file.
	 * Files that already exist in newDir are left in oldDir.
	 * oldDir is deleted once it is empty.
	 *
	 * @param oldDir data folder of the old plugin name
	 * @param newDir current data folder
	 * @param dataFileName main data file, e.g. locations.yml
	 * @return true if the old folder was migrated
	 * @throws IOException if a file could not be moved
	 */
	public static boolean migrate(Path oldDir, Path newDir, String dataFileName) throws IOException {
		if (!Files.isDirectory(oldDir) || Files.exists(newDir.resolve(dataFileName))) {
			return false;
		}

		if (!Files.exists(newDir)) {
			// Same parent folder, so this is a plain rename
			Files.createDirectories(newDir.getParent());
			Files.move(oldDir, newDir);
			return true;
		}

		try (DirectoryStream<Path> entries = Files.newDirectoryStream(oldDir)) {
			for (Path entry : entries) {
				Path target = newDir.resolve(entry.getFileName().toString());
				if (!Files.exists(target)) {
					Files.move(entry, target);
				}
			}
		}

		try (DirectoryStream<Path> entries = Files.newDirectoryStream(oldDir)) {
			if (!entries.iterator().hasNext()) {
				Files.delete(oldDir);
			}
		}
		return true;
	}
}
