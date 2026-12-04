package sc.fiji.oc3dsd.runtime;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Apple-chip Java cannot load the pinned TensorFlow 1.15 (Intel-only macOS
 * natives), so 2D StarDist must stop before the runtime repair is offered.
 * Regression for a Mac user (Apple M2, Fiji's Intel download started without
 * Rosetta) whose every run ended in "Could not load TensorFlow" followed by
 * advice to reinstall the runtime, which could never help.
 */
public class AppleChipJavaTest {

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Test
    public void onlyNativeAppleChipMacJavaIsBlocked() {
        assertTrue(AppleChipJava.isAppleChipJava("Mac OS X", "aarch64"));
        assertTrue(AppleChipJava.isAppleChipJava("Darwin", "arm64"));
        assertFalse("Intel Java under Rosetta runs TensorFlow 1.15",
                AppleChipJava.isAppleChipJava("Mac OS X", "x86_64"));
        assertFalse(AppleChipJava.isAppleChipJava("Windows 11", "aarch64"));
        assertFalse(AppleChipJava.isAppleChipJava("Linux", "aarch64"));
        assertFalse(AppleChipJava.isAppleChipJava(null, null));
    }

    @Test
    public void currentFijiLayoutWithIntelJavaCanRestart() throws IOException {
        File fiji = temp.newFolder("Fiji");
        assertTrue(new File(fiji, "Fiji.app/Contents/MacOS").mkdirs());
        assertTrue(new File(fiji, "java/macos64/zulu21-macosx_x64").mkdirs());

        assertEquals(new File(fiji, "Fiji.app"), AppleChipJava.launcherBundle(fiji));
        assertEquals(new File(fiji, "java/macos64"), AppleChipJava.intelJavaDir(fiji));
    }

    @Test
    public void appleChipDownloadHasNoIntelJava() throws IOException {
        File fiji = temp.newFolder("Fiji");
        assertTrue(new File(fiji, "Fiji.app/Contents").mkdirs());
        assertTrue(new File(fiji, "java/macos-arm64/zulu21-macosx_aarch64").mkdirs());
        assertTrue("an empty folder is not a Java", new File(fiji, "java/macos64").mkdirs());

        assertNull(AppleChipJava.intelJavaDir(fiji));
    }

    @Test
    public void olderLayoutWhereTheFijiFolderIsTheBundle() throws IOException {
        File fiji = temp.newFolder("Fiji.app");
        assertTrue(new File(fiji, "Contents/MacOS").mkdirs());
        assertTrue(new File(fiji, "java/macosx/jdk8").mkdirs());

        assertEquals(fiji, AppleChipJava.launcherBundle(fiji));
        assertEquals(new File(fiji, "java/macosx"), AppleChipJava.intelJavaDir(fiji));
        assertNull(AppleChipJava.launcherBundle(temp.newFolder("plain")));
        assertNull(AppleChipJava.launcherBundle(null));
    }

    @Test
    public void restartWaitsForThisFijiThenOpensTheBundleAsIntel() {
        File bundle = new File("/Users/someone/Fiji/Fiji.app");
        List<String> command = AppleChipJava.relaunchCommand("4242", bundle);

        assertEquals("/bin/sh", command.get(0));
        assertEquals("-c", command.get(1));
        String script = command.get(2);
        assertTrue(script.contains("kill -0 \"$1\""));
        assertTrue(script.contains("open -n --arch x86_64 \"$2\""));
        assertEquals("4242", command.get(4));
        assertEquals(bundle.getAbsolutePath(), command.get(5));
    }

    @Test
    public void messagesNeverSuggestReinstallingTheRuntime() {
        for (String message : new String[] {AppleChipJava.restartMessage(),
                AppleChipJava.noIntelJavaMessage()}) {
            assertTrue(message.contains("Intel"));
            assertFalse(message.contains("Install Runtime"));
            assertFalse("3D mode is a different method, not a substitute",
                    message.contains("3D"));
        }
        assertTrue(AppleChipJava.restartMessage().contains("Open using Rosetta"));
        assertTrue(AppleChipJava.noIntelJavaMessage().contains("Open using Rosetta"));
    }
}
