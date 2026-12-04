package sc.fiji.oc3dsd.runtime;

import ij.IJ;
import ij.ImageJ;
import ij.gui.GenericDialog;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Stops 2D StarDist before it tries to load TensorFlow on a Mac whose Fiji runs
 * on Apple-chip (arm64) Java.
 *
 * <p>The pinned TensorFlow 1.15 ships native code for Intel Macs only
 * ({@code darwin-x86_64} in {@code libtensorflow_jni-1.15.0.jar}). Apple-chip
 * Java cannot load it, so every 2D run fails, and reinstalling the runtime or
 * deleting TensorFlow's crash flag cannot help. Fiji's macOS launcher is
 * universal: started under Rosetta it runs as Intel and uses an Intel Java if
 * the Fiji folder has one ({@code java/macos64}, present in Fiji's Intel
 * download). When that Java is there the user is offered a one-click restart in
 * Intel mode; otherwise the message says how to get it.
 */
public final class AppleChipJava {

    static final String TITLE = "3D Objects Counter - StarDist";

    private AppleChipJava() {
    }

    /** True for macOS Java running natively on an Apple chip (not under Rosetta). */
    static boolean isAppleChipJava(String osName, String osArch) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        String arch = osArch == null ? "" : osArch.toLowerCase(Locale.ROOT);
        boolean mac = os.startsWith("mac") || os.contains("darwin");
        return mac && (arch.equals("aarch64") || arch.equals("arm64"));
    }

    /** The Fiji folder's Intel Java, or null when it has none. */
    static File intelJavaDir(File fijiDir) {
        if (fijiDir == null) return null;
        for (String name : new String[] {"macos64", "macosx"}) {
            File dir = new File(new File(fijiDir, "java"), name);
            String[] entries = dir.list();
            if (entries != null && entries.length > 0) return dir;
        }
        return null;
    }

    /**
     * The Fiji.app bundle macOS starts: {@code <fiji>/Fiji.app} in current Fiji
     * downloads, or the Fiji folder itself when it is the bundle (older layout).
     */
    static File launcherBundle(File fijiDir) {
        if (fijiDir == null) return null;
        File inner = new File(fijiDir, "Fiji.app");
        if (new File(inner, "Contents").isDirectory()) return inner;
        if (fijiDir.getName().endsWith(".app") && new File(fijiDir, "Contents").isDirectory()) return fijiDir;
        return null;
    }

    static String manualSteps() {
        return "To do it by hand: quit Fiji, select Fiji.app in Finder, choose Get Info, "
                + "tick \"Open using Rosetta\", and start Fiji again.";
    }

    static String restartMessage() {
        return "2D StarDist needs Fiji running on Intel Java, and this Fiji is running on "
                + "Apple-chip Java.\n\n"
                + "Restart Fiji in Intel mode now? Fiji will close (save any open work first) "
                + "and reopen in Intel mode.\n\n"
                + manualSteps();
    }

    static String noIntelJavaMessage() {
        return "2D StarDist needs Fiji running on Intel Java, and this Fiji has only "
                + "Apple-chip Java.\n\n"
                + "Download Fiji for macOS x86-64 (Intel) from "
                + "https://imagej.net/software/fiji/downloads. In Finder, select its Fiji.app, "
                + "choose Get Info, tick \"Open using Rosetta\", then start it and install "
                + "this plugin there.";
    }

    /**
     * Shell command that waits for this Fiji to exit (up to 10 minutes; it gives
     * up if Fiji is still open, for example when the user cancels quitting) and
     * then starts the bundle as Intel.
     */
    static List<String> relaunchCommand(String pid, File bundle) {
        String script = "i=0; while kill -0 \"$1\" 2>/dev/null; do i=$((i+1)); "
                + "[ $i -gt 600 ] && exit 0; sleep 1; done; "
                + "open -n --arch x86_64 \"$2\" || exec arch -x86_64 \"$2/Contents/MacOS/fiji-macos\"";
        return Arrays.asList("/bin/sh", "-c", script, "oc3dsd-intel-restart", pid,
                bundle.getAbsolutePath());
    }

    /**
     * Handles Apple-chip Java before 2D detection.
     *
     * @return true when 2D StarDist cannot run here and the caller must stop
     */
    public static boolean blocks2D(boolean interactive) {
        if (!isAppleChipJava(System.getProperty("os.name"), System.getProperty("os.arch"))) {
            return false;
        }
        File fijiDir = PinnedRuntimeInstaller.resolveFijiDir();
        File bundle = launcherBundle(fijiDir);
        boolean canRestart = bundle != null && intelJavaDir(fijiDir) != null;

        IJ.log("StarDist: " + (canRestart ? restartMessage() : noIntelJavaMessage()).replace("\n\n", " "));
        if (!interactive || GraphicsEnvironment.isHeadless()) return true;

        if (!canRestart) {
            IJ.error(TITLE, noIntelJavaMessage());
            return true;
        }
        GenericDialog dialog = new GenericDialog("StarDist needs Intel mode");
        dialog.addMessage(restartMessage());
        dialog.setOKLabel("Restart in Intel mode");
        dialog.showDialog();
        if (dialog.wasCanceled()) return true;

        try {
            String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
            ProcessBuilder helper = new ProcessBuilder(relaunchCommand(pid, bundle));
            helper.redirectErrorStream(true);
            helper.redirectOutput(new File("/dev/null"));
            helper.start();
        } catch (Exception e) {
            IJ.error(TITLE, "Could not restart Fiji automatically (" + e.getMessage() + ").\n\n"
                    + manualSteps());
            return true;
        }
        ImageJ ij = IJ.getInstance();
        if (ij != null) {
            ij.quit();
        } else {
            System.exit(0);
        }
        return true;
    }
}
