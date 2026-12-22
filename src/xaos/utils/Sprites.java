package xaos.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Where each picture in graphics.ini lies on its sheet. The coordinates are
 * those of the original 1024 x 1024 sheets, also when a sheet has more detail.
 */
public final class Sprites {

    /** Sheets with twice the detail, made from the original ones. */
    public static final String DETAILED_FOLDER = "data/graphics-2x";

    public static final int SHEET_SIZE = 1024;
    private static final int COLUMN = 64;
    private static final int ROW = 32;
    /** Pictures of people and animals that can turn have one row per direction. */
    private static final int DIRECTIONS = 5;

    public static final class Sprite {
        public final String name;
        public final String sheet;
        public final int x;
        public final int y;
        public final int width;
        public final int height;
        public final int frameWidth;
        public final int frameHeight;

        private Sprite(String name, String sheet, int x, int y, int frameWidth, int frameHeight, int frames, int rows) {
            this.name = name;
            this.sheet = sheet;
            this.x = x;
            this.y = y;
            this.frameWidth = frameWidth;
            this.frameHeight = frameHeight;
            this.width = Math.min(SHEET_SIZE - x, frameWidth * frames);
            this.height = Math.min(SHEET_SIZE - y, frameHeight * rows);
        }
    }

    private Sprites() {
    }

    public static List<Sprite> load(Path gameFolder) throws IOException {
        Properties ini = new Properties();
        try (InputStream in = Files.newInputStream(gameFolder.resolve("graphics.ini"))) {
            ini.load(in);
        }
        Set<String> turning = turningEntities(gameFolder.resolve("data/livingentities.xml"));

        Set<String> names = new TreeSet<String>();
        for (String key : ini.stringPropertyNames()) {
            if (key.startsWith("[") && key.endsWith("]TILE_X")) {
                names.add(key.substring(1, key.indexOf(']')));
            }
        }

        List<Sprite> sprites = new ArrayList<Sprite>();
        Set<String> used = new HashSet<String>();
        for (String name : names) {
            String sheet = find(ini, name, "TEXTURE_FILE");
            if (sheet == null) {
                continue;
            }
            int width = number(ini, name, "TILE_WIDTH", COLUMN);
            int height = number(ini, name, "TILE_HEIGHT", ROW);
            int frames = Math.max(1, number(ini, name, "ANIMATION_TILES", 1));
            int rows = turning.contains(name) ? DIRECTIONS : 1;

            // Windows can't tell "roof_nsew" and "roof_NSEW" apart
            String fileName = name;
            for (int i = 2; !used.add(fileName.toLowerCase(Locale.ROOT)); i++) {
                fileName = name + "-" + i;
            }
            add(sprites, ini, fileName, name, sheet, "", width, height, frames, rows);
            add(sprites, ini, fileName + "-rotated", name, sheet, "_ROT", width, height, frames, 1);
        }
        return sprites;
    }

    private static void add(List<Sprite> sprites, Properties ini, String fileName, String name, String sheet,
            String suffix, int width, int height, int frames, int rows) {
        int x = number(ini, name, "TILE_X" + suffix, -1) * COLUMN;
        int y = number(ini, name, "TILE_Y" + suffix, -1) * ROW;
        if (x >= 0 && y >= 0 && width > 0 && height > 0 && x + width <= SHEET_SIZE && y + height <= SHEET_SIZE) {
            sprites.add(new Sprite(fileName, sheet, x, y, width, height, frames, rows));
        }
    }

    /** Looks at "grass_N" first, then at "grass", like the game does. */
    private static String find(Properties ini, String name, String property) {
        for (String header = name;;) {
            String value = ini.getProperty("[" + header + "]" + property);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
            int end = header.lastIndexOf('_');
            if (end <= 0) {
                return null;
            }
            header = header.substring(0, end);
        }
    }

    private static int number(Properties ini, String name, String property, int defaultValue) {
        // A position is never shared
        String value = property.startsWith("TILE_X") || property.startsWith("TILE_Y")
                ? ini.getProperty("[" + name + "]" + property)
                : find(ini, name, property);
        try {
            return value == null ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static Set<String> turningEntities(Path xml) throws IOException {
        Set<String> turning = new HashSet<String>();
        try {
            NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile())
                    .getElementsByTagName("facingDirections");
            for (int i = 0; i < nodes.getLength(); i++) {
                Node entity = nodes.item(i).getParentNode();
                if (Boolean.parseBoolean(nodes.item(i).getTextContent().trim())) {
                    String id = ((Element) entity).getAttribute("id");
                    turning.add(id.isEmpty() ? entity.getNodeName() : id);
                    NodeList others = ((Element) entity).getElementsByTagName("altGraphics");
                    for (int j = 0; j < others.getLength(); j++) {
                        turning.add(others.item(j).getTextContent().trim());
                    }
                }
            }
        } catch (javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException e) {
            throw new IOException(e);
        }
        return turning;
    }
}
