package xaos.launcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the Steam install of Towns, in any Steam library on this computer.
 */
final class SteamLocator {

    static final String FOLDER_PROPERTY = "towns.steamFolder";

    private static final Pattern LIBRARY_PATH = Pattern.compile("\"path\"\\s+\"([^\"]+)\"");

    private SteamLocator() {
    }

    /**
     * @return the Towns folder, or null if there is none
     */
    static Path find() {
        String configured = System.getProperty(FOLDER_PROPERTY);
        if (configured != null) {
            return Paths.get(configured);
        }

        for (Path library : libraries()) {
            Path towns = library.resolve("steamapps").resolve("common").resolve("towns");
            if (Files.isDirectory(towns)) {
                return towns;
            }
        }
        return null;
    }

    private static Set<Path> libraries() {
        Set<Path> libraries = new LinkedHashSet<Path>();
        for (String variable : new String[] {"ProgramFiles(x86)", "ProgramFiles"}) {
            String programFiles = System.getenv(variable);
            if (programFiles != null) {
                addWithLinkedLibraries(libraries, Paths.get(programFiles, "Steam"));
            }
        }
        addWithLinkedLibraries(libraries, Paths.get(System.getProperty("user.home"), ".steam", "steam"));
        return libraries;
    }

    private static void addWithLinkedLibraries(Set<Path> libraries, Path steam) {
        libraries.add(steam);

        Path list = steam.resolve("steamapps").resolve("libraryfolders.vdf");
        if (!Files.isRegularFile(list)) {
            return;
        }
        try {
            Matcher matcher = LIBRARY_PATH.matcher(new String(Files.readAllBytes(list), StandardCharsets.UTF_8));
            while (matcher.find()) {
                libraries.add(Paths.get(matcher.group(1).replace("\\\\", "\\")));
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not read " + list + ": " + e);
        }
    }
}
