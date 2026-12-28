package io.github.unimat45.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataFolderMigrationTest {
	private static final String FILE = "locations.yml";

	@TempDir
	Path plugins;

	private Path oldDir;
	private Path newDir;

	@BeforeEach
	void setUp() {
		oldDir = plugins.resolve("coordonates-finder");
		newDir = plugins.resolve("CoordSync");
	}

	private static void write(Path path, String content) throws IOException {
		Files.createDirectories(path.getParent());
		Files.write(path, content.getBytes(StandardCharsets.UTF_8));
	}

	private static String read(Path path) throws IOException {
		return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
	}

	@Test
	void renamesOldFolderWhenNewOneIsMissing() throws Exception {
		write(oldDir.resolve(FILE), "old");
		write(oldDir.resolve(FILE + ".broken-2026"), "backup");

		assertTrue(DataFolderMigration.migrate(oldDir, newDir, FILE));

		assertFalse(Files.exists(oldDir));
		assertEquals("old", read(newDir.resolve(FILE)));
		assertEquals("backup", read(newDir.resolve(FILE + ".broken-2026")));
	}

	@Test
	void movesFilesIntoExistingFolderWithoutDataFile() throws Exception {
		write(oldDir.resolve(FILE), "old");
		write(oldDir.resolve("same-name"), "from old");
		write(newDir.resolve("same-name"), "from new");

		assertTrue(DataFolderMigration.migrate(oldDir, newDir, FILE));

		assertEquals("old", read(newDir.resolve(FILE)));
		// Never overwrites: the conflicting file stays in the old folder, which is kept
		assertEquals("from new", read(newDir.resolve("same-name")));
		assertEquals("from old", read(oldDir.resolve("same-name")));
	}

	@Test
	void deletesOldFolderOnceEmpty() throws Exception {
		write(oldDir.resolve(FILE), "old");
		Files.createDirectories(newDir);

		assertTrue(DataFolderMigration.migrate(oldDir, newDir, FILE));

		assertFalse(Files.exists(oldDir));
		assertEquals("old", read(newDir.resolve(FILE)));
	}

	@Test
	void leavesEverythingAloneWhenNewFolderHasData() throws Exception {
		write(oldDir.resolve(FILE), "old");
		write(newDir.resolve(FILE), "new");

		assertFalse(DataFolderMigration.migrate(oldDir, newDir, FILE));

		assertEquals("old", read(oldDir.resolve(FILE)));
		assertEquals("new", read(newDir.resolve(FILE)));
	}

	@Test
	void doesNothingWithoutOldFolder() throws Exception {
		assertFalse(DataFolderMigration.migrate(oldDir, newDir, FILE));
		assertFalse(Files.exists(newDir));
	}
}
