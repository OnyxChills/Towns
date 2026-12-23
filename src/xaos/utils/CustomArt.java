package xaos.utils;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import xaos.Towns;
import xaos.utils.Sprites.Sprite;

/**
 * Puts the player's own pictures over those on the sheets. The files are named
 * after the picture in graphics.ini that they replace.
 */
public final class CustomArt {

    public static final String FOLDER = "my-art";

    private static Map<String, Path> detailedSheets = new HashMap<String, Path>();
    private static Map<String, List<Sprite>> spritesBySheet;
    private static Map<String, Path> files;

    private CustomArt() {
    }

    /**
     * @return the version of a sheet with twice the detail if there is one,
     *         otherwise the original
     */
    public static String detailedSheet(String original, String sheet) {
        Path detailed = detailedSheets.get(sheet);
        return detailed != null ? detailed.toString() : original;
    }

    /** Sets the sheets that have a version with twice the detail. To be called before the game starts. */
    public static void setDetailedSheets(Map<String, Path> sheets) {
        detailedSheets = sheets;
    }

    /** Draws the player's pictures on a sheet. */
    static void apply(String sheet, ImageData image) {
        findFiles();
        if (files.isEmpty() || image.getWidth() < Sprites.SHEET_SIZE || image.getHeight() != image.getWidth()) {
            return;
        }
        for (Sprite sprite : spritesBySheet.getOrDefault(sheet, new ArrayList<Sprite>())) {
            Path file = files.get(sprite.name.toLowerCase(Locale.ROOT));
            if (file == null) {
                continue;
            }
            try {
                BufferedImage picture = ImageIO.read(file.toFile());
                if (picture == null) {
                    throw new IOException("not a picture");
                }
                draw(picture, sprite, image);
            } catch (IOException e) {
                Log.log(Log.LEVEL_ERROR, "Could not read " + file + ": " + e.getMessage(), "CustomArt");
            }
        }
    }

    /** Several threads can read sheets at the same time. */
    private static synchronized void findFiles() {
        try {
            if (files == null) {
                load();
            }
        } catch (IOException e) {
            files = new HashMap<String, Path>();
            Log.log(Log.LEVEL_ERROR, "Could not read the folder " + FOLDER + ": " + e, "CustomArt");
        }
    }

    private static void load() throws IOException {
        Map<String, Path> found = new HashMap<String, Path>();
        spritesBySheet = new HashMap<String, List<Sprite>>();
        Path folder = Paths.get(System.getProperty(Towns.USER_HOME_PROPERTY, System.getProperty("user.home")), FOLDER);
        if (Files.isDirectory(folder)) {
            List<Path> pictures;
            try (Stream<Path> all = Files.walk(folder)) {
                pictures = all.filter(file -> file.toString().toLowerCase(Locale.ROOT).endsWith(".png")).sorted()
                        .collect(Collectors.toList());
            }
            for (Path file : pictures) {
                String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                found.put(name.substring(0, name.length() - 4), file);
            }
        }
        if (!found.isEmpty()) {
            Map<String, Path> unknown = new HashMap<String, Path>(found);
            for (Sprite sprite : Sprites.load(Paths.get(""))) {
                spritesBySheet.computeIfAbsent(sprite.sheet, k -> new ArrayList<Sprite>()).add(sprite);
                unknown.remove(sprite.name.toLowerCase(Locale.ROOT));
            }
            for (Path file : unknown.values()) {
                Log.log(Log.LEVEL_ERROR, "No picture in the game has the name of " + file, "CustomArt");
            }
        }
        files = found;
    }

    private static void draw(BufferedImage picture, Sprite sprite, ImageData image) {
        int scale = image.getWidth() / Sprites.SHEET_SIZE;
        int width = sprite.width * scale;
        int height = sprite.height * scale;
        ByteBuffer pixels = image.getImagePixels();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = picture.getRGB(x * picture.getWidth() / width, y * picture.getHeight() / height);
                int i = ((sprite.y * scale + y) * image.getWidth() + sprite.x * scale + x) * 4;
                pixels.put(i, (byte) (pixel >> 16));
                pixels.put(i + 1, (byte) (pixel >> 8));
                pixels.put(i + 2, (byte) pixel);
                pixels.put(i + 3, (byte) (pixel >>> 24));
            }
        }
    }
}
