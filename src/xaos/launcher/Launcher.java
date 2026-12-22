package xaos.launcher;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

import xaos.Towns;
import xaos.utils.CustomArt;
import xaos.utils.Sprites;
import xaos.utils.Sprites.Sprite;

/**
 * Starts the game. The original art, font and audio can't be redistributed, so
 * on the first run they are copied from the player's own Steam install.
 */
public final class Launcher {

    private static final String TITLE = "Towns";
    private static final String SHARPER_ART = "sharper-art";

    private Launcher() {
    }

    public static void main(String[] args) {
        try {
            if (!prepareAssets(Paths.get("").toAbsolutePath())) {
                return;
            }
            useOwnUserFolder();
            sharpenArt(Paths.get("").toAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            showError("Towns could not start.\n\n" + e);
            System.exit(1);
        }
        Towns.main(args);
    }

    /**
     * @return false if the player cancelled
     */
    private static boolean prepareAssets(Path gameFolder) throws IOException {
        GameAssets assets = GameAssets.fromIniFiles(gameFolder);
        if (assets.missing().isEmpty()) {
            return true;
        }

        Path steamFolder = SteamLocator.find();
        while (true) {
            if (steamFolder == null) {
                steamFolder = askForFolder();
                if (steamFolder == null) {
                    return false;
                }
            }

            assets.copyMissingFrom(steamFolder);
            List<String> stillMissing = assets.missing();
            if (stillMissing.isEmpty()) {
                return true;
            }

            showError("Some game files were not found in:\n" + steamFolder
                    + "\n\nMissing: " + summarize(stillMissing)
                    + "\n\nPlease choose the folder where Steam installed Towns.");
            if (GraphicsEnvironment.isHeadless()) {
                return false;
            }
            steamFolder = null;
        }
    }

    /**
     * Keeps saves and options apart from the Steam version's, which are in
     * ".towns" in the home folder.
     */
    private static void useOwnUserFolder() throws IOException {
        if (System.getProperty(Towns.USER_HOME_PROPERTY) == null) {
            Path folder = Paths.get(System.getProperty("user.home"), "Towns Revived");
            Files.createDirectories(folder);
            System.setProperty(Towns.USER_HOME_PROPERTY, folder.toString());
        }
    }

    /**
     * Without sharper art the game still runs, with the original art, so nothing
     * that goes wrong here stops it.
     */
    private static void sharpenArt(Path gameFolder) {
        ProgressWindow window = null;
        try {
            List<Sprite> sprites = Sprites.load(gameFolder);
            Path userHome = Paths.get(System.getProperty(Towns.USER_HOME_PROPERTY));
            // Outside the game folder, so that a new version of the game finds them too
            Upscaler upscaler = new Upscaler(gameFolder, GameAssets.artFolder(gameFolder),
                    userHome.resolve(SHARPER_ART), sprites);
            boolean finished = true;
            try {
                if (!upscaler.missing().isEmpty()) {
                    useSystemLook();
                    window = new ProgressWindow(TITLE);
                    finished = upscaler.run(window);
                }
            } finally {
                CustomArt.setDetailedSheets(upscaler.finished());
            }
            if (finished) {
                ArtFolders.create(upscaler.finished(), userHome, sprites);
            }
        } catch (Exception | LinkageError | OutOfMemoryError e) {
            e.printStackTrace();
        } finally {
            if (window != null) {
                window.close();
            }
        }
    }

    private static Path askForFolder() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Towns was not found. Start with -D" + SteamLocator.FOLDER_PROPERTY + "=<folder>");
            return null;
        }
        useSystemLook();
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose the folder where Steam installed Towns");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File selected = chooser.getSelectedFile();
        return selected == null ? null : selected.toPath();
    }

    private static void showError(String message) {
        System.err.println(message);
        if (!GraphicsEnvironment.isHeadless()) {
            useSystemLook();
            JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void useSystemLook() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // The default look works too
        }
    }

    private static String summarize(List<String> files) {
        int shown = Math.min(5, files.size());
        String text = String.join(", ", files.subList(0, shown));
        return files.size() > shown ? text + " and " + (files.size() - shown) + " more" : text;
    }
}
