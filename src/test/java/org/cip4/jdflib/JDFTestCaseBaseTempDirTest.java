package org.cip4.jdflib;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JDFTestCaseBaseTempDirTest
{

	@Test
	void testProcessTempPath()
	{
		assertTrue(JDFTestCaseBase.sm_dirTestDataTemp.startsWith(JDFTestCaseBase.sm_dirTestDataTempBase));
		assertTrue(JDFTestCaseBase.sm_dirTestDataTemp.endsWith(File.separator));
		assertTrue(JDFTestCaseBase.sm_dirTestDataTemp.contains("pid_" + ProcessHandle.current().pid() + File.separator));
	}

	@Test
	void testCleanupDeletesWholeBaseWhenStale(@TempDir final Path tempDir) throws IOException
	{
		final File tempBase = Files.createDirectory(tempDir.resolve("temp-base")).toFile();
		assertTrue(tempBase.isDirectory());
		final long now = System.currentTimeMillis();
		final File currentProcessDir = createProcessDir(tempBase, ProcessHandle.current().pid(), "current.txt");
		final File foreignProcessDir = createProcessDir(tempBase, ProcessHandle.current().pid() + 100_000L, "foreign.txt");
		Files.setLastModifiedTime(tempBase.toPath(), FileTime.fromMillis(now - 3_700_000L));

		JDFTestCaseBase.cleanupStaleProcessTempDirsForTests(tempBase.toPath());

		assertFalse(tempBase.exists());
		assertFalse(currentProcessDir.exists());
		assertFalse(foreignProcessDir.exists());
	}

	@Test
	void testCleanupKeepsFreshBaseAndPerProcessDirs(@TempDir final Path tempDir) throws IOException
	{
		final File tempBase = Files.createDirectory(tempDir.resolve("temp-base")).toFile();
		assertTrue(tempBase.isDirectory());
		final long now = System.currentTimeMillis();
		final File currentProcessDir = createProcessDir(tempBase, ProcessHandle.current().pid(), "current.txt");
		final File foreignProcessDir = createProcessDir(tempBase, ProcessHandle.current().pid() + 100_000L, "foreign.txt");
		Files.setLastModifiedTime(tempBase.toPath(), FileTime.fromMillis(now - 300_000L));

		JDFTestCaseBase.cleanupStaleProcessTempDirsForTests(tempBase.toPath());

		assertTrue(tempBase.isDirectory());
		assertTrue(currentProcessDir.isDirectory());
		assertTrue(foreignProcessDir.isDirectory());
	}

	private File createProcessDir(final File tempBase, final long pid, final String marker) throws IOException
	{
		final File dir = new File(tempBase, "pid_" + pid);
		assertTrue(dir.mkdirs() || dir.isDirectory());
		assertTrue(new File(dir, marker).createNewFile());
		return dir;
	}
}
