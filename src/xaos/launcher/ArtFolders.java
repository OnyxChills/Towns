package xaos.launcher;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import xaos.utils.CustomArt;
import xaos.utils.Sprites;
import xaos.utils.Sprites.Sprite;

/**
 * Two folders for players who want to draw their own art: one with every
 * picture as a file of its own, to start from, and one for the new versions.
 */
final class ArtFolders {

    private static final String ORIGINALS = "original-art";
    private static final String README = "README.txt";

    private ArtFolders() {
    }

    static void create(Path gameFolder, Path userHome, Collection<Sprite> sprites) throws IOException {
        Path custom = userHome.resolve(CustomArt.FOLDER);
        Files.createDirectories(custom);
        Path originals = userHome.resolve(ORIGINALS);
        // Written last, so it is only there once all the pictures are
        Path readme = originals.resolve(README);
        if (Files.exists(readme)) {
            return;
        }

        Map<String, BufferedImage> sheets = new HashMap<String, BufferedImage>();
        for (Sprite sprite : sprites) {
            if (!sheets.containsKey(sprite.sheet)) {
                Path file = gameFolder.resolve(Sprites.DETAILED_FOLDER).resolve(sprite.sheet);
                sheets.put(sprite.sheet, Files.isRegularFile(file) ? ImageIO.read(file.toFile()) : null);
            }
            BufferedImage sheet = sheets.get(sprite.sheet);
            if (sheet == null) {
                continue;
            }
            int scale = sheet.getWidth() / Sprites.SHEET_SIZE;
            Path folder = originals.resolve(sprite.sheet.replace(".png", ""));
            Files.createDirectories(folder);
            ImageIO.write(sheet.getSubimage(sprite.x * scale, sprite.y * scale, sprite.width * scale,
                    sprite.height * scale), "png", folder.resolve(sprite.name + ".png").toFile());
        }
        Files.writeString(readme, String.join(System.lineSeparator(),
                "YOUR OWN ART",
                "",
                "This folder has every picture in the game as a file of its own, at the size",
                "the game draws it on a large screen.",
                "",
                "1. Copy the picture you want to change into the \"" + CustomArt.FOLDER + "\" folder next to",
                "   this one. Keep its name. Subfolders are fine.",
                "2. Edit the copy and keep it a PNG of the same size.",
                "3. Restart the game.",
                "",
                "To go back, take your picture out of \"" + CustomArt.FOLDER + "\". Changes in this folder do",
                "nothing.",
                "",
                "Animations are one wide picture with the frames next to each other. People",
                "and animals that can turn have one row for each direction.",
                "",
                "Some names share one picture on the original sheet. Changing one of them",
                "changes the others too.",
                "",
                "These are the original Towns pictures, so please do not share them.",
                ""));
    }
}
