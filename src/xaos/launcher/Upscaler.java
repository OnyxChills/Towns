package xaos.launcher;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.imageio.ImageIO;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import xaos.utils.Sprites;
import xaos.utils.Sprites.Sprite;

/**
 * Gives the original sheets twice the detail, on the player's own computer: the
 * original art can't be redistributed, and neither can sheets made from it.
 */
final class Upscaler {

    interface Progress {
        /** @return false to stop */
        boolean update(int done, int total);
    }

    static final int SCALE = 2;
    /** To be raised when the same original gives another result, so that the sheets are made again. */
    private static final int VERSION = 1;
    private static final int SIZE = Sprites.SHEET_SIZE;
    private static final String MODEL = "data/upscaler/realesr-animevideov3-x2.onnx";
    /** Extra pixels on each side, so that the network does not darken the edges. */
    private static final int MARGIN = 8;
    private static final int BLOCK = 256;
    /** Alpha from which a pixel's own color counts, also at the edge of a picture. */
    private static final int SOLID = 200;
    /** Alpha below which a pixel is as good as invisible. */
    private static final int INVISIBLE = 16;

    private final Path artFolder;
    private final Path outputFolder;
    private final Path model;
    private final Map<String, List<Sprite>> sheets = new TreeMap<String, List<Sprite>>();
    /** Where the detailed version of each sheet goes. */
    private final Map<String, Path> outputs = new TreeMap<String, Path>();

    Upscaler(Path gameFolder, Path artFolder, Path outputFolder, Collection<Sprite> sprites) throws IOException {
        this.artFolder = artFolder;
        this.outputFolder = outputFolder;
        this.model = gameFolder.resolve(MODEL);
        for (Sprite sprite : sprites) {
            sheets.computeIfAbsent(sprite.sheet, k -> new ArrayList<Sprite>()).add(sprite);
        }
        for (Map.Entry<String, List<Sprite>> entry : sheets.entrySet()) {
            Path original = artFolder.resolve(entry.getKey());
            if (Files.isRegularFile(original)) {
                String name = entry.getKey().replace(".png", "") + "-" + fingerprint(original, entry.getValue()) + ".png";
                outputs.put(entry.getKey(), outputFolder.resolve(name));
            }
        }
    }

    /** Differs when the original or the places of the pictures on it differ. */
    private static String fingerprint(Path original, List<Sprite> sprites) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Files.readAllBytes(original));
            digest.update((byte) VERSION);
            for (Sprite sprite : sprites) {
                digest.update((sprite.x + "," + sprite.y + "," + sprite.width + "," + sprite.height + ","
                        + sprite.frameWidth + "," + sprite.frameHeight + ";").getBytes(StandardCharsets.US_ASCII));
            }
            return HexFormat.of().formatHex(digest.digest(), 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    /** The sheets that have no detailed version yet. */
    List<String> missing() {
        List<String> missing = new ArrayList<String>(outputs.keySet());
        missing.removeAll(finished().keySet());
        return missing;
    }

    /** The detailed versions that are there, by the name of the original. */
    Map<String, Path> finished() {
        Map<String, Path> finished = new HashMap<String, Path>(outputs);
        finished.values().removeIf(file -> !Files.isRegularFile(file));
        return finished;
    }

    /**
     * @return false if it was stopped. Finished sheets are kept.
     */
    boolean run(Progress progress) throws IOException, OrtException, InterruptedException {
        List<String> todo = missing();
        if (todo.isEmpty()) {
            return true;
        }
        Files.createDirectories(outputFolder);

        OrtEnvironment environment = OrtEnvironment.getEnvironment();
        environment.setTelemetry(false);
        try (OrtSession.SessionOptions options = new OrtSession.SessionOptions()) {
            // Many small pictures: one thread for each is faster than all threads on one
            options.setIntraOpNumThreads(1);
            try (OrtSession session = environment.createSession(model.toString(), options)) {
                return upscale(environment, session, todo, progress);
            }
        }
    }

    private boolean upscale(OrtEnvironment environment, OrtSession session, List<String> todo, Progress progress)
            throws IOException, InterruptedException {
        int threads = Math.max(1, Math.min(16, Runtime.getRuntime().availableProcessors() - 1));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            Map<String, BufferedImage> images = new LinkedHashMap<String, BufferedImage>();
            Map<String, List<int[]>> areas = new LinkedHashMap<String, List<int[]>>();
            int total = 0;
            for (String sheet : todo) {
                BufferedImage image = read(artFolder.resolve(sheet));
                if (image != null) {
                    List<int[]> list = areas(image, sheets.get(sheet));
                    images.put(sheet, image);
                    areas.put(sheet, list);
                    total += pixels(list);
                }
            }

            int done = 0;
            for (Map.Entry<String, BufferedImage> entry : images.entrySet()) {
                String sheet = entry.getKey();
                int[] pixels = entry.getValue().getRGB(0, 0, SIZE, SIZE, null, 0, SIZE);
                // Ground and wall blocks have to keep their exact outline to fit together
                boolean exactOutline = sheet.startsWith("terrain") || sheet.startsWith("walls");

                List<int[]> list = areas.get(sheet);
                List<Future<int[]>> results = new ArrayList<Future<int[]>>();
                for (int[] area : list) {
                    results.add(pool.submit(() -> upscale(environment, session, pixels, area, exactOutline)));
                }

                BufferedImage detailed = new BufferedImage(SIZE * SCALE, SIZE * SCALE, BufferedImage.TYPE_INT_ARGB);
                for (int i = 0; i < list.size(); i++) {
                    int[] area = list.get(i);
                    int width = area[2] * SCALE;
                    detailed.setRGB(area[0] * SCALE, area[1] * SCALE, width, area[3] * SCALE, get(results.get(i)), 0, width);
                    done += area[2] * area[3];
                    if (!progress.update(done, total)) {
                        return false;
                    }
                }
                write(detailed, outputs.get(sheet));
            }
        } finally {
            // The session must stay open until no thread uses it, or the game crashes
            pool.shutdownNow();
            pool.awaitTermination(1, java.util.concurrent.TimeUnit.HOURS);
        }
        return true;
    }

    private static BufferedImage read(Path file) throws IOException {
        BufferedImage image = ImageIO.read(file.toFile());
        return image != null && image.getWidth() == SIZE && image.getHeight() == SIZE ? image : null;
    }

    private static void write(BufferedImage image, Path file) throws IOException {
        // A half-written file must not look like a finished one
        Path partial = file.resolveSibling(file.getFileName() + ".part");
        ImageIO.write(image, "png", partial.toFile());
        Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private static int[] get(Future<int[]> result) throws IOException, InterruptedException {
        try {
            return result.get();
        } catch (ExecutionException e) {
            throw new IOException(e.getCause());
        }
    }

    private static int pixels(List<int[]> areas) {
        int pixels = 0;
        for (int[] area : areas) {
            pixels += area[2] * area[3];
        }
        return pixels;
    }

    /**
     * The areas to upscale, as x, y, width, height. Each picture is done by
     * itself, so that its neighbors on the sheet don't bleed into it. Larger
     * ones go first because some hold smaller ones.
     */
    private static List<int[]> areas(BufferedImage image, List<Sprite> sprites) {
        Map<List<Integer>, int[]> unique = new LinkedHashMap<List<Integer>, int[]>();
        boolean[] covered = new boolean[SIZE * SIZE];
        for (Sprite sprite : sprites) {
            for (int y = sprite.y; y + sprite.frameHeight <= sprite.y + sprite.height; y += sprite.frameHeight) {
                for (int x = sprite.x; x + sprite.frameWidth <= sprite.x + sprite.width; x += sprite.frameWidth) {
                    int[] area = { x, y, sprite.frameWidth, sprite.frameHeight };
                    unique.put(List.of(x, y, sprite.frameWidth, sprite.frameHeight), area);
                    for (int row = y; row < y + sprite.frameHeight; row++) {
                        java.util.Arrays.fill(covered, row * SIZE + x, row * SIZE + x + sprite.frameWidth, true);
                    }
                }
            }
        }

        List<int[]> areas = new ArrayList<int[]>(unique.values());
        areas.removeIf(area -> isEmpty(image, area, null));
        Collections.sort(areas, (a, b) -> Integer.compare(b[2] * b[3], a[2] * a[3]));

        // What graphics.ini doesn't name goes under the rest
        List<int[]> all = new ArrayList<int[]>();
        for (int y = 0; y < SIZE; y += BLOCK) {
            for (int x = 0; x < SIZE; x += BLOCK) {
                int[] block = { x, y, BLOCK, BLOCK };
                if (!isEmpty(image, block, covered)) {
                    all.add(block);
                }
            }
        }
        all.addAll(areas);
        return all;
    }

    private static boolean isEmpty(BufferedImage image, int[] area, boolean[] ignore) {
        for (int y = area[1]; y < area[1] + area[3]; y++) {
            for (int x = area[0]; x < area[0] + area[2]; x++) {
                if (image.getRGB(x, y) >>> 24 != 0 && (ignore == null || !ignore[y * SIZE + x])) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int[] upscale(OrtEnvironment environment, OrtSession session, int[] sheet, int[] area,
            boolean exactOutline) throws OrtException {
        int width = area[2];
        int height = area[3];
        int[] pixels = new int[width * height];
        boolean solid = true;
        for (int y = 0; y < height; y++) {
            System.arraycopy(sheet, (area[1] + y) * SIZE + area[0], pixels, y * width, width);
        }
        for (int pixel : pixels) {
            solid &= pixel >>> 24 == 255;
        }

        int[] result = network(environment, session, solid ? pixels : fillTransparent(pixels, width, height), width, height);
        int[] outline = null;
        if (!solid && !exactOutline) {
            int[] alpha = new int[pixels.length];
            for (int i = 0; i < pixels.length; i++) {
                alpha[i] = (pixels[i] >>> 24) * 0x010101;
            }
            outline = network(environment, session, alpha, width, height);
        }
        for (int i = 0; i < result.length; i++) {
            int x = i % (width * SCALE) / SCALE;
            int y = i / (width * SCALE) / SCALE;
            int alpha = outline != null ? outline[i] & 0xFF : pixels[y * width + x] >>> 24;
            result[i] = alpha << 24 | result[i] & 0xFFFFFF;
        }
        return result;
    }

    /**
     * Gives invisible pixels, and see-through ones along the edge, the color of
     * the nearest other pixel. Their own is often a stray one, which would show
     * as dots along the edge. Shadows inside a picture keep theirs.
     */
    private static int[] fillTransparent(int[] pixels, int width, int height) {
        int[] filled = pixels.clone();
        int[] queue = new int[pixels.length];
        boolean[] known = new boolean[pixels.length];
        int size = 0;
        for (int i = 0; i < pixels.length; i++) {
            int alpha = pixels[i] >>> 24;
            if (alpha >= SOLID || alpha >= INVISIBLE && !isEdge(pixels, width, height, i % width, i / width)) {
                known[i] = true;
                queue[size++] = i;
            }
        }
        if (size == 0) {
            return filled;
        }
        for (int next = 0; next < size; next++) {
            int i = queue[next];
            int x = i % width;
            int y = i / width;
            for (int side = 0; side < 4; side++) {
                int nx = x + (side == 0 ? 1 : side == 1 ? -1 : 0);
                int ny = y + (side == 2 ? 1 : side == 3 ? -1 : 0);
                if (nx >= 0 && ny >= 0 && nx < width && ny < height && !known[ny * width + nx]) {
                    known[ny * width + nx] = true;
                    filled[ny * width + nx] = filled[i];
                    queue[size++] = ny * width + nx;
                }
            }
        }
        return filled;
    }

    private static boolean isEdge(int[] pixels, int width, int height, int x, int y) {
        for (int ny = Math.max(0, y - 1); ny <= Math.min(height - 1, y + 1); ny++) {
            for (int nx = Math.max(0, x - 1); nx <= Math.min(width - 1, x + 1); nx++) {
                if (pixels[ny * width + nx] >>> 24 < INVISIBLE) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int[] network(OrtEnvironment environment, OrtSession session, int[] pixels, int width, int height)
            throws OrtException {
        int paddedWidth = width + 2 * MARGIN;
        int paddedHeight = height + 2 * MARGIN;
        int plane = paddedWidth * paddedHeight;
        float[] input = new float[plane * 3];
        for (int y = 0; y < paddedHeight; y++) {
            int sourceY = Math.max(0, Math.min(height - 1, y - MARGIN));
            for (int x = 0; x < paddedWidth; x++) {
                int pixel = pixels[sourceY * width + Math.max(0, Math.min(width - 1, x - MARGIN))];
                int i = y * paddedWidth + x;
                input[i] = (pixel >> 16 & 0xFF) / 255f;
                input[i + plane] = (pixel >> 8 & 0xFF) / 255f;
                input[i + 2 * plane] = (pixel & 0xFF) / 255f;
            }
        }

        float[] output = new float[plane * 3 * SCALE * SCALE];
        try (OnnxTensor tensor = OnnxTensor.createTensor(environment, FloatBuffer.wrap(input),
                new long[] { 1, 3, paddedHeight, paddedWidth });
                OrtSession.Result result = session.run(Collections.singletonMap("in", tensor))) {
            ((OnnxTensor) result.get(0)).getFloatBuffer().get(output);
        }

        int outputPlane = plane * SCALE * SCALE;
        int[] upscaled = new int[width * height * SCALE * SCALE];
        for (int y = 0; y < height * SCALE; y++) {
            for (int x = 0; x < width * SCALE; x++) {
                int i = (y + MARGIN * SCALE) * paddedWidth * SCALE + x + MARGIN * SCALE;
                upscaled[y * width * SCALE + x] = channel(output[i]) << 16 | channel(output[i + outputPlane]) << 8
                        | channel(output[i + 2 * outputPlane]);
            }
        }
        return upscaled;
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255)));
    }
}
