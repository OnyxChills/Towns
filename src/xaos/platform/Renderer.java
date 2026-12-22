package xaos.platform;

import java.nio.ByteBuffer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.GdxRuntimeException;

/**
 * Draws textured and plain rectangles. Everything the game shows goes through here.
 * Rectangles with the same texture are collected, and drawn together.
 */
public final class Renderer {

    /** How the current color changes a texture */
    public enum Tint {
        /** The texture keeps its own colors */
        NONE,
        /** The color darkens the texture */
        MULTIPLY,
        /** The color lightens the texture */
        ADD
    }

    /** Position (3), color (4), place in the texture (2) and tint (1) */
    private static final int VERTEX_SIZE = 10;
    private static final int MAX_RECTANGLES = 4096;

    private static final String VERTEX_SHADER = """
            attribute vec3 a_position;
            attribute vec4 a_color;
            attribute vec2 a_texCoord;
            attribute float a_tint;
            uniform mat4 u_projection;
            varying vec4 v_color;
            varying vec2 v_texCoord;
            varying float v_tint;

            void main() {
                v_color = clamp(a_color, 0.0, 1.0);
                v_texCoord = a_texCoord;
                v_tint = a_tint;
                gl_Position = u_projection * vec4(a_position, 1.0);
            }
            """;

    /** The tint is the number of its constant in Tint */
    private static final String FRAGMENT_SHADER = """
            #ifdef GL_ES
            precision highp float;
            #endif
            varying vec4 v_color;
            varying vec2 v_texCoord;
            varying float v_tint;
            uniform sampler2D u_texture;

            void main() {
                vec4 color = texture2D(u_texture, v_texCoord);
                if (v_tint > 1.5) {
                    color = vec4(min(color.rgb + v_color.rgb, 1.0), color.a * v_color.a);
                } else if (v_tint > 0.5) {
                    color *= v_color;
                }
                // Invisible pixels must not hide what is behind them
                if (color.a <= 0.0) {
                    discard;
                }
                gl_FragColor = color;
            }
            """;

    private static ShaderProgram shader;
    private static Mesh mesh;
    private static int whiteTexture;

    private static final float[] vertices = new float[MAX_RECTANGLES * 4 * VERTEX_SIZE];
    private static int size = 0;

    private static int texture;
    private static float tint;
    private static float red = 1;
    private static float green = 1;
    private static float blue = 1;
    private static float opacity = 1;
    private static float zoom = 1;

    private Renderer() {
    }

    static void open() {
        shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        if (!shader.isCompiled()) {
            throw new GdxRuntimeException(shader.getLog());
        }

        mesh = new Mesh(false, MAX_RECTANGLES * 4, MAX_RECTANGLES * 6,
                new VertexAttribute(Usage.Position, 3, "a_position"), //$NON-NLS-1$
                new VertexAttribute(Usage.ColorUnpacked, 4, "a_color"), //$NON-NLS-1$
                new VertexAttribute(Usage.TextureCoordinates, 2, "a_texCoord"), //$NON-NLS-1$
                new VertexAttribute(Usage.Generic, 1, "a_tint")); //$NON-NLS-1$

        // Two triangles for each rectangle
        short[] indices = new short[MAX_RECTANGLES * 6];
        for (int i = 0; i < MAX_RECTANGLES; i++) {
            int vertex = i * 4;
            indices[i * 6] = (short) vertex;
            indices[i * 6 + 1] = (short) (vertex + 1);
            indices[i * 6 + 2] = (short) (vertex + 2);
            indices[i * 6 + 3] = (short) (vertex + 2);
            indices[i * 6 + 4] = (short) (vertex + 3);
            indices[i * 6 + 5] = (short) vertex;
        }
        mesh.setIndices(indices);

        ByteBuffer white = BufferUtils.newByteBuffer(4);
        white.put(new byte[] {-1, -1, -1, -1}).flip();
        whiteTexture = createTexture();
        loadTexture(whiteTexture, 1, 1, true, white, false);
    }

    /**
     * Prepares the whole window for drawing, with (0, 0) at the top left
     *
     * @param width of the window, in screen pixels
     * @param height of the window, in screen pixels
     * @param scale screen pixels for each pixel of what is being drawn
     * @param depth the lowest z that is visible is -depth
     */
    public static void init(int width, int height, float scale, int depth) {
        flush();
        Gdx.gl.glViewport(0, 0, width, height);
        Gdx.gl.glDisable(GL20.GL_DITHER);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shader.bind();
        shader.setUniformMatrix("u_projection", new Matrix4().setToOrtho(0, width / scale, height / scale, 0, -depth, 1)); //$NON-NLS-1$
        shader.setUniformi("u_texture", 0); //$NON-NLS-1$
    }

    static void clear() {
        size = 0;
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
    }

    /**
     * Draws the rectangles that were collected
     */
    static void flush() {
        if (size == 0) {
            return;
        }

        Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, texture);
        shader.bind();
        mesh.setVertices(vertices, 0, size);
        mesh.render(shader, GL20.GL_TRIANGLES, 0, size / (4 * VERTEX_SIZE) * 6);
        size = 0;
    }

    /**
     * Starts a series of rectangles, 4 vertices each
     */
    public static void begin(int newTexture, Tint newTint) {
        if (newTexture != texture) {
            flush();
            texture = newTexture;
        }
        tint = newTint.ordinal();
    }

    /**
     * Color of the next vertices. It stays until the next change.
     */
    public static void setColor(float newRed, float newGreen, float newBlue, float newOpacity) {
        red = newRed;
        green = newGreen;
        blue = newBlue;
        opacity = newOpacity;
    }

    public static void vertex(float x, float y, float z, float texX, float texY) {
        if (size == vertices.length) {
            flush();
        }
        vertices[size++] = x * zoom;
        vertices[size++] = y * zoom;
        vertices[size++] = z;
        vertices[size++] = red;
        vertices[size++] = green;
        vertices[size++] = blue;
        vertices[size++] = opacity;
        vertices[size++] = texX;
        vertices[size++] = texY;
        vertices[size++] = tint;
    }

    /**
     * Fills a rectangle with the current color. It ends the series that begin() started.
     */
    public static void fillRect(float x0, float y0, float x1, float y1) {
        begin(whiteTexture, Tint.MULTIPLY);
        vertex(x0, y0, 0, 0, 0);
        vertex(x0, y1, 0, 0, 0);
        vertex(x1, y1, 0, 0, 0);
        vertex(x1, y0, 0, 0, 0);
    }

    /**
     * Enlarges what is drawn until popZoom()
     */
    public static void pushZoom(float newZoom) {
        zoom = newZoom;
    }

    public static void popZoom() {
        zoom = 1;
    }

    /**
     * @param on true to hide what is behind something with a higher z
     */
    public static void setDepthTest(boolean on) {
        flush();
        if (on) {
            Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
            Gdx.gl.glDepthFunc(GL20.GL_LEQUAL);
        } else {
            Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        }
    }

    /**
     * @return the id of a new texture without pixels
     */
    public static int createTexture() {
        return Gdx.gl.glGenTexture();
    }

    /**
     * Sets the size and the pixels of a texture
     *
     * @param pixels one byte per color, 3 or 4 per pixel
     * @param smooth true to blend the pixels when the texture is drawn smaller than it is
     */
    public static void loadTexture(int id, int width, int height, boolean hasAlpha, ByteBuffer pixels, boolean smooth) {
        flush();
        int format = getFormat(hasAlpha);
        Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, id);
        Gdx.gl.glPixelStorei(GL20.GL_UNPACK_ALIGNMENT, 1);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_NEAREST);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, smooth ? GL20.GL_LINEAR : GL20.GL_NEAREST);
        Gdx.gl.glTexImage2D(GL20.GL_TEXTURE_2D, 0, format, width, height, 0, format, GL20.GL_UNSIGNED_BYTE, pixels);
    }

    /**
     * Changes the pixels of a texture that keeps its size
     */
    public static void updateTexture(int id, int width, int height, boolean hasAlpha, ByteBuffer pixels) {
        flush();
        Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, id);
        Gdx.gl.glPixelStorei(GL20.GL_UNPACK_ALIGNMENT, 1);
        Gdx.gl.glTexSubImage2D(GL20.GL_TEXTURE_2D, 0, 0, 0, width, height, getFormat(hasAlpha), GL20.GL_UNSIGNED_BYTE, pixels);
    }

    public static void deleteTexture(int id) {
        flush();
        Gdx.gl.glDeleteTexture(id);
    }

    /**
     * @return the frame that is being drawn, 4 bytes (RGBA) per pixel, the lowest row first
     */
    public static ByteBuffer readPixels(int width, int height) {
        flush();
        ByteBuffer pixels = BufferUtils.newByteBuffer(width * height * 4);
        Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
        Gdx.gl.glReadPixels(0, 0, width, height, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, pixels);
        return pixels;
    }

    private static int getFormat(boolean hasAlpha) {
        return hasAlpha ? GL20.GL_RGBA : GL20.GL_RGB;
    }
}
