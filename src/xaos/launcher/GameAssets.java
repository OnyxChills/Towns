package xaos.launcher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

/**
 * The art, font and audio files that the .ini files ask for. Files that are
 * already in the game folder are never replaced, so new art can sit next to
 * the original.
 */
final class GameAssets {

    private final Path gameFolder;
    private final Set<String> files = new TreeSet<String>();

    private GameAssets(Path gameFolder) {
        this.gameFolder = gameFolder;
    }

    static GameAssets fromIniFiles(Path gameFolder) throws IOException {
        Properties main = load(gameFolder.resolve("towns.ini"));
        Properties graphics = load(gameFolder.resolve("graphics.ini"));
        Properties audio = load(gameFolder.resolve("audio.ini"));

        GameAssets assets = new GameAssets(gameFolder);
        for (String key : graphics.stringPropertyNames()) {
            if (key.equals("FONT_FILE")) {
                assets.add("", graphics.getProperty(key));
            } else if (key.endsWith("_FILE")) {
                assets.add(main.getProperty("GRAPHICS_FOLDER"), graphics.getProperty(key));
            }
        }
        for (String key : audio.stringPropertyNames()) {
            assets.add(main.getProperty("AUDIO_FOLDER"), audio.getProperty(key));
        }
        return assets;
    }

    static Path artFolder(Path gameFolder) throws IOException {
        return gameFolder.resolve(load(gameFolder.resolve("towns.ini")).getProperty("GRAPHICS_FOLDER").trim());
    }

    private static Properties load(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        }
        return properties;
    }

    private void add(String folder, String name) {
        if (!name.trim().isEmpty()) {
            files.add(Path.of(folder + name.trim()).normalize().toString());
        }
    }

    List<String> missing() {
        List<String> missing = new ArrayList<String>();
        for (String file : files) {
            if (!Files.isRegularFile(gameFolder.resolve(file))) {
                missing.add(file);
            }
        }
        return missing;
    }

    void copyMissingFrom(Path source) throws IOException {
        for (String file : missing()) {
            Path from = source.resolve(file);
            if (!Files.isRegularFile(from)) {
                continue;
            }
            Path to = gameFolder.resolve(file);
            Files.createDirectories(to.getParent());

            // A half-copied file must not look like a finished one
            Path partial = to.resolveSibling(to.getFileName() + ".part");
            Files.copy(from, partial, StandardCopyOption.REPLACE_EXISTING);
            Files.move(partial, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
