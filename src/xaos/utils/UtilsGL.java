package xaos.utils;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.PixelGrabber;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.imageio.ImageIO;

import xaos.Towns;
import xaos.data.GlobalEventData;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.MainPanel;
import xaos.platform.Input;
import xaos.platform.PlatformException;
import xaos.platform.Renderer;
import xaos.platform.Window;
import xaos.property.PropertyFile;
import xaos.tiles.Cell;
import xaos.tiles.Tile;
import de.matthiasmann.twl.utils.PNGDecoder;
import de.matthiasmann.twl.utils.PNGDecoder.Format;


public final class UtilsGL {

	/** Width and height of a sprite sheet with one pixel per game pixel */
	private static final int SHEET_SIZE = 1024;

	// Textures
	private static final HashMap<String, ImageData> cachedImages = new HashMap<String, ImageData> ();
	/** Images that other threads are reading, or have read */
	private static final HashMap<String, Future<ImageData>> preloadedImages = new HashMap<String, Future<ImageData>> ();
	private static final int MAX_READERS = 8;
	private static final HashMap<String, boolean[][]> cachedTextureAlphas = new HashMap<String, boolean[][]> ();

	// Screen pixels for each pixel of what is being drawn
	private static float pixelScale = 1;

	private static int lastWindowWidth;
	private static int lastWindowHeight;


	/**
	 * Opens the window with the given size, and stays here until the player closes it
	 */
	public static void openWindow (int width, int height, boolean bFullScreen, Window.Content content) {
		lastWindowWidth = width;
		lastWindowHeight = height;
		Window.open ("Towns", loadImage ("icon.png").getImagePixels (), width, height, bFullScreen, content);
	}


	/**
	 * Prepares drawing, once the window is open
	 */
	public static void initGL () {
		try {
			UiScale.update ();
			UtilFont.createTexture ();
			setNativeCursor ();
		}
		catch (Exception e) {
			Log.log (Log.LEVEL_ERROR, e.toString (), "UtilsGL"); //$NON-NLS-1$
			Game.exit ();
		}

		initGLModes ();
	}


	public static void initGLModes () {
		Renderer.init (Window.getWidth (), Window.getHeight (), UiScale.get (), World.MAP_WIDTH * World.MAP_HEIGHT + 68);
		setZoom (1);
	}


	public static boolean isFullScreen () {
		return Window.isFullscreen ();
	}


	public static void onResize (int width, int height, boolean fullScreen) {
		if (!fullScreen) {
			lastWindowWidth = width;
			lastWindowHeight = height;
		}
	}


	public static void toggleFullScreen () {
		try {
			if (Window.isFullscreen ()) {
				Window.setSize (lastWindowWidth, lastWindowHeight);
			} else {
				lastWindowWidth = Window.getWidth ();
				lastWindowHeight = Window.getHeight ();
				Window.setFullscreen ();
			}
		}
		catch (PlatformException e) {
			Log.log (Log.LEVEL_ERROR, e.toString (), "UtilsGL"); //$NON-NLS-1$
			Game.exit ();
		}
	}


	public static int getLastWindowWidth () {
		return lastWindowWidth;
	}


	public static int getLastWindowHeight () {
		return lastWindowHeight;
	}


	public static int getMouseX () {
		return (int) (Input.getMouseX () / UiScale.get ());
	}


	public static int getMouseY () {
		return (int) (Input.getMouseY () / UiScale.get ());
	}


	public static int getMouseEventX () {
		return (int) (Input.getEventMouseX () / UiScale.get ());
	}


	public static int getMouseEventY () {
		return (int) (Input.getEventMouseY () / UiScale.get ());
	}


	/**
	 * Width in game pixels
	 */
	public static int getWidth () {
		return (int) (Window.getWidth () / UiScale.get ());
	}


	/**
	 * Height in game pixels
	 */
	public static int getHeight () {
		return (int) (Window.getHeight () / UiScale.get ());
	}


	/**
	 * Applies the interface scale to the current window
	 */
	public static void updateScale () {
		if (UiScale.update ()) {
			UtilFont.createTexture ();
			try {
				setNativeCursor ();
			}
			catch (Exception e) {
				Log.log (Log.LEVEL_ERROR, e.toString (), "UtilsGL"); //$NON-NLS-1$
			}
		}
	}


	private static void setNativeCursor () throws Exception {
		final File cursorFile = new File (Towns.getPropertiesString ("GRAPHICS_FOLDER") + Towns.getPropertiesString (PropertyFile.PROPERTY_FILE_GRAPHICS, "CURSOR_FILE"));
		BufferedImage imageCursor = ImageIO.read (cursorFile);

		// Whole multiples only
		int zoom = Math.max (1, Math.round (UiScale.get ()));
		int width = imageCursor.getWidth () * zoom;
		int height = imageCursor.getHeight () * zoom;

		int[] pixels = new int [width * height];
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				pixels[y * width + x] = imageCursor.getRGB (x / zoom, y / zoom);
			}
		}

		try {
			Window.setCursor (width, height, pixels);
		}
		catch (PlatformException e) {
			Log.log (Log.LEVEL_ERROR, "No native cursor support.", UtilsGL.class.getCanonicalName ());
		}
	}


	/**
	 * Starts drawing with a texture, which the current color darkens
	 */
	public static void begin (int textureID) {
		Renderer.begin (textureID, Renderer.Tint.MULTIPLY);
	}


	/**
	 * Starts drawing with a texture in its own colors
	 */
	public static void beginUntinted (int textureID) {
		Renderer.begin (textureID, Renderer.Tint.NONE);
	}


	public static void setColor (float red, float green, float blue) {
		Renderer.setColor (red, green, blue, 1);
	}


	public static void setColor (float red, float green, float blue, float opacity) {
		Renderer.setColor (red, green, blue, opacity);
	}


	/**
	 * Moves a coordinate to the closest edge between two screen pixels. A texture
	 * that covers only part of a pixel can show the neighbor in its sheet there.
	 */
	private static float snap (float coordinate) {
		return Math.round (coordinate * pixelScale) / pixelScale;
	}


	/**
	 * @param zoom Zoom of what is drawn from now on, on top of the scale of the interface
	 */
	public static void setZoom (float zoom) {
		pixelScale = UiScale.get () * zoom;
	}


	public static void drawTextureZ (int x0, int y0, int x1, int y1, float texX0, float texY0, float texX1, float texY1, int z) {
		Renderer.vertex (snap (x0), snap (y0), z, texX0, texY0);
		Renderer.vertex (snap (x0), snap (y1), z, texX0, texY1);
		Renderer.vertex (snap (x1), snap (y1), z, texX1, texY1);
		Renderer.vertex (snap (x1), snap (y0), z, texX1, texY0);
	}


	public static void drawTexture (int x0, int y0, int x1, int y1, float texX0, float texY0, float texX1, float texY1, ColorGL color) {
		setColor (color.r, color.g, color.b);
		drawTexture (x0, y0, x1, y1, texX0, texY0, texX1, texY1);
	}


	public static void drawTexture (int x0, int y0, int x1, int y1, float texX0, float texY0, float texX1, float texY1, ColorGL color, float transparency) {
		setColor (color.r, color.g, color.b, transparency);
		drawTexture (x0, y0, x1, y1, texX0, texY0, texX1, texY1);
	}


	public static void drawTexture (int x0, int y0, int x1, int y1, float texX0, float texY0, float texX1, float texY1) {
		Renderer.vertex (snap (x0), snap (y0), 0, texX0, texY0);
		Renderer.vertex (snap (x0), snap (y1), 0, texX0, texY1);
		Renderer.vertex (snap (x1), snap (y1), 0, texX1, texY1);
		Renderer.vertex (snap (x1), snap (y0), 0, texX1, texY0);
	}


	public static void drawTexture (int x0, int y0, int x1, int y1, int x2, int y2, int x3, int y3, float texX0, float texY0, float texX1, float texY1) {
		Renderer.vertex (snap (x0), snap (y0), 0, texX0, texY0);
		Renderer.vertex (snap (x1), snap (y1), 0, texX0, texY1);
		Renderer.vertex (snap (x2), snap (y2), 0, texX1, texY1);
		Renderer.vertex (snap (x3), snap (y3), 0, texX1, texY0);
	}


	public static void drawString (String sMessage, int x, int y) {
		drawString (sMessage, x, y, null);
	}


	public static void drawStringZ (String sMessage, int x, int y, int z) {
		drawStringZ (sMessage, x, y, null, z);
	}


	public static void drawString (String sMessage, int x, int y, ColorGL color) {
		drawStringZ (sMessage, x, y, color, 0);
	}


	public static void drawStringZ (String sMessage, int x, int y, ColorGL color, int z) {
		drawStringZ (sMessage, x, y, color, z, 1);
	}


	/**
	 * @param size 1 for the normal size of the font
	 */
	public static void drawStringZ (String sMessage, int x, int y, ColorGL color, int z, float size) {
		if (sMessage == null) {
			return;
		}

		if (color == null) {
			setColor (1, 1, 1);
		} else {
			setColor (color.r, color.g, color.b);
		}

		float penX = x;
		for (int i = 0; i < sMessage.length (); i++) {
			CharDef cd = UtilFont.getCharDef (sMessage.charAt (i));
			if (cd == null) {
				continue;
			}

			// Whole screen pixels, or the text would be blurry
			float x0 = snap (penX + cd.xOffset * size);
			float y0 = snap (y + cd.yOffset * size);
			drawCharZ (x0, y0, x0 + cd.width * size, y0 + cd.height * size, cd, z);
			penX += cd.xAdvance * size;
		}
		setColor (1, 1, 1);
	}


	private static void drawCharZ (float x0, float y0, float x1, float y1, CharDef cd, int z) {
		Renderer.vertex (x0, y0, z, cd.texX0, cd.texY0);
		Renderer.vertex (x0, y1, z, cd.texX0, cd.texY1);
		Renderer.vertex (x1, y1, z, cd.texX1, cd.texY1);
		Renderer.vertex (x1, y0, z, cd.texX1, cd.texY0);
	}


	public static void drawStringWithBorder (String sMessage, int x, int y, ColorGL color, ColorGL colorBorder) {
		// Borde
		UtilsGL.drawString (sMessage, x - 1, y - 1, colorBorder);
		UtilsGL.drawString (sMessage, x - 1, y, colorBorder);
		UtilsGL.drawString (sMessage, x - 1, y + 1, colorBorder);
		UtilsGL.drawString (sMessage, x, y - 1, colorBorder);
		UtilsGL.drawString (sMessage, x, y + 1, colorBorder);
		UtilsGL.drawString (sMessage, x + 1, y - 1, colorBorder);
		UtilsGL.drawString (sMessage, x + 1, y, colorBorder);
		UtilsGL.drawString (sMessage, x + 1, y + 1, colorBorder);

		// Centro
		UtilsGL.drawString (sMessage, x, y, color);
	}


	public static void drawStringWithBorderZ (String sMessage, int x, int y, ColorGL color, ColorGL colorBorder, int z) {
		// Borde
		UtilsGL.drawStringZ (sMessage, x - 1, y - 1, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x - 1, y, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x - 1, y + 1, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x, y - 1, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x, y + 1, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x + 1, y - 1, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x + 1, y, colorBorder, z);
		UtilsGL.drawStringZ (sMessage, x + 1, y + 1, colorBorder, z);

		// Centro
		UtilsGL.drawStringZ (sMessage, x, y, color, z);
	}


	/**
	 * Fills a rectangle with one color, without any texture
	 */
	public static void fillRect (int x0, int y0, int x1, int y1, ColorGL color, float opacity) {
		setColor (color.r, color.g, color.b, opacity);
		Renderer.fillRect (snap (x0), snap (y0), snap (x1), snap (y1));
		setColor (1, 1, 1);
	}


	public static void drawTooltip (String tooltip, int tooltipX, int tooltipY, int renderWidth, int renderHeight) {
		if (tooltip != null) {
			int tooltipWidth = UtilFont.getWidth (tooltip);
			int tooltipHeight = UtilFont.MAX_HEIGHT;
			tooltipX = PanelStyle.keepInside (tooltipX, tooltipWidth, PanelStyle.TOOLTIP_PADDING_X, renderWidth);
			tooltipY = PanelStyle.keepInside (tooltipY, tooltipHeight, PanelStyle.TOOLTIP_PADDING_Y, renderHeight);

			PanelStyle.renderTooltipPanel (tooltipX, tooltipY, tooltipWidth, tooltipHeight);
			begin (Game.TEXTURE_FONT_ID);
			UtilsGL.drawString (tooltip, tooltipX, tooltipY, PanelStyle.COLOR_TEXT);
		}
	}


	/**
	 * deletes the texture with the given id
	 * 
	 * @param texture
	 */
	public static void deleteTexture (TextureData texture) {
		Renderer.deleteTexture (texture.getTextureID ());
		if (texture.getFileName () != null) {
			cachedImages.remove (texture.getFileName ());
			cachedImages.put (texture.getFileName (), new ImageData (texture));
			cachedTextureAlphas.remove (texture.getFileName ());
		}
	}


	public static ImageData loadImage (String imageFile) {
		return loadImage (imageFile, false);
	}


	/**
	 * loads a image file and returns its data.
	 * 
	 * @param imageFile
	 * @param reload
	 * @return
	 */
	public static ImageData loadImage (String imageFile, boolean reload) {
		if (cachedImages.containsKey (imageFile)) {
			if (!reload) {
				return cachedImages.get (imageFile);
			} else {
				ImageData image = cachedImages.get (imageFile);
				if (image instanceof TextureData) {
					deleteTexture ((TextureData) image);
				}
			}
		}

		Future<ImageData> preloaded = preloadedImages.remove (imageFile);
		ImageData imageData = null;
		if (preloaded != null) {
			try {
				imageData = preloaded.get ();
			}
			catch (InterruptedException | ExecutionException e) {
				Log.log (Log.LEVEL_ERROR, "Reading image " + imageFile + " ahead failed: " + e, "UtilsGL");
			}
		}
		if (imageData == null) {
			imageData = readImage (imageFile);
		}

		if (imageData != null) {
			cachedImages.put (imageFile, imageData);
		} else {
			Log.log (Log.LEVEL_ERROR, "Failed to load image " + imageFile, "UtilsGL");
		}

		return imageData;
	}


	/**
	 * Starts to read images on other threads, all at the same time. loadImage() and loadTexture() then pick them up.
	 */
	public static void preloadImages (Collection<String> imageFiles) {
		int threads = Math.max (1, Math.min (MAX_READERS, Runtime.getRuntime ().availableProcessors ()));
		ExecutorService readers = Executors.newFixedThreadPool (threads, task -> {
			Thread thread = new Thread (task, "Image reader");
			thread.setDaemon (true);
			return thread;
		});
		for (String imageFile : imageFiles) {
			if (imageFile != null && !cachedImages.containsKey (imageFile) && !preloadedImages.containsKey (imageFile)) {
				preloadedImages.put (imageFile, readers.submit ( () -> readImage (imageFile)));
			}
		}
		readers.shutdown ();
	}


	/**
	 * Reads an image from disk. Can be used on any thread.
	 *
	 * @return null if it can't be read
	 */
	private static ImageData readImage (String imageFile) {
		ImageData imageData = null;
		try {
			// Primero miramos que no estén en alguna carpeta de mod
			File fUserFolder = new File (Game.getUserFolder ());
			if (fUserFolder.exists () && fUserFolder.isDirectory ()) {
				ArrayList<String> alMods = Game.getModsLoaded ();
				if (alMods != null && alMods.size () > 0) {
					for (int i = 0; i < alMods.size (); i++) {
						String sModTexture = fUserFolder.getAbsolutePath () + System.getProperty ("file.separator") + Game.MODS_FOLDER1 + System.getProperty ("file.separator") + alMods.get (i) + System.getProperty ("file.separator") + Towns.getPropertiesString ("GRAPHICS_FOLDER") + System.getProperty ("file.separator") + imageFile;
						File fTexture = new File (sModTexture);
						if (fTexture.exists ()) {
							imageData = loadImageData (sModTexture, imageFile);
							break;
						}
					}
				}
			}
			if (imageData == null) {
				String sOriginal = Towns.getPropertiesString ("GRAPHICS_FOLDER") + System.getProperty ("file.separator") + imageFile;
				imageData = loadImageData (CustomArt.detailedSheet (sOriginal, imageFile), imageFile);
			}
		}
		catch (IOException e) {
			// e.printStackTrace();
			Log.log (Log.LEVEL_DEBUG, "Fast decoding of image [" + imageFile + "] failed: " + e.toString (), "UtilsGL");
			// return null;
		}

		// try to load the image over java ImageIO instead
		if (imageData == null) {
			try {
				imageData = loadImageDataImageIO (Towns.getPropertiesString ("GRAPHICS_FOLDER") + System.getProperty ("file.separator") + imageFile, imageFile);
			}
			catch (IOException e) {
				Log.log (Log.LEVEL_ERROR, "ImageIO decoding of image [" + imageFile + "] failed: " + e.toString (), "UtilsGL");
			}
		}

		if (imageData != null) {
			CustomArt.apply (imageFile, imageData);
			imageData.clearPixels ();
		}

		return imageData;
	}


	/**
	 * loads the image data using the faster pngdecoder
	 * 
	 * @param imageFile
	 * @return
	 */
	private static ImageData loadImageData (String imageFile, String imageName) throws IOException {
		InputStream in = null;
		try {
			in = new FileInputStream (imageFile);
			PNGDecoder decoder = new PNGDecoder (in);

			int width = decoder.getWidth ();
			int height = decoder.getHeight ();

			ByteBuffer buffer = ByteBuffer.allocateDirect (4 * decoder.getWidth () * decoder.getHeight ());
			decoder.decode (buffer, decoder.getWidth () * 4, Format.RGBA);
			buffer.flip ();

			ImageData image = new ImageData (imageName, width, height, buffer, true);
			return image;
		}
		finally {
			if (in != null) {
				in.close ();
			}
		}
	}


	private static ImageData loadImageDataImageIO (String imageFile, String imageName) throws IOException {
		BufferedImage image = ImageIO.read (new File (imageFile));
		ByteBuffer byteBuffer = ByteBuffer.allocateDirect (4 * image.getWidth () * image.getHeight ());
		byteBuffer.rewind ();
		IntBuffer intBuffer = byteBuffer.asIntBuffer ();
		intBuffer.rewind ();

		int[] buffer = new int [image.getWidth ()];
		for (int y = 0; y < image.getHeight (); ++y) {
			image.getRGB (0, y, image.getWidth (), 1, buffer, 0, image.getWidth ());
			for (int x = 0; x < image.getWidth (); ++x) {
				int value = buffer[x];

				// convert ARGB to RGBA
				value = (value << 8) | (value >>> 24);
				intBuffer.put (value);
			}
		}
		byteBuffer.flip ();

		return new ImageData (imageName, image.getWidth (), image.getHeight (), byteBuffer, true);
	}


	/**
	 * Loads the given texture and returns it. If the texture has been loaded before then it is returned from cache or if reloaded is true then it is reloaded from disk.
	 * 
	 * @param imageFile
	 * @param reload should the texture be reloaded when it was cached before?
	 * @return
	 */
	public static TextureData loadTexture (String imageFile, boolean reload) {
		if (imageFile == null) {
			return null;
		}

		ImageData image = cachedImages.get (imageFile);
		if (image == null || reload) {
			image = loadImage (imageFile, reload);
		}

		if (image != null) {
			if (image instanceof TextureData && !reload) {
				TextureData texture = (TextureData) image;
				return texture;
			} else {
				TextureData texture;
				if (image instanceof TextureData) {
					texture = (TextureData) image;
				} else {
					int textureID = Renderer.createTexture ();
					texture = new TextureData (image, textureID);
					texture.clearPixels ();
					cachedImages.put (imageFile, texture);
				}

				loadTexture (image, texture.getTextureID ());
				return texture;
			}
		}

		return null; // can't load
	}


	/**
	 * Loads a texture into video memory
	 * 
	 * @param imageFile
	 * @return the texture ID, 0 if something fails, -1 in special cases (air)
	 */
	public static TextureData loadTexture (String imageFile) {
		return loadTexture (imageFile, false);
	}


	/**
	 * Loads a texture from a image data. Note that these textures are not cached at all.
	 * 
	 * @param image
	 * @return
	 */
	public static TextureData loadTexture (ImageData image) {
		int textureID = Renderer.createTexture ();
		TextureData texture = new TextureData (image, textureID);
		loadTexture (texture, textureID);

		return texture;
	}


	/**
	 * reloads the changed texture data into the video memory
	 * 
	 * @param texture
	 */
	public static void reloadTexture (TextureData texture) {
		Renderer.updateTexture (texture.getTextureID (), texture.getWidth (), texture.getHeight (), texture.hasAlpha (), texture.getImagePixels ());
	}


	private static void loadTexture (ImageData image, int id) {
		// A sheet with extra detail is often drawn smaller than it is. Blend its pixels then, so that no lines go missing.
		Renderer.loadTexture (id, image.getWidth (), image.getHeight (), image.hasAlpha (), image.getImagePixels (), image.getWidth () > SHEET_SIZE);
	}


	/**
	 * Return the Image pixels in RGBA format.
	 * 
	 * @param image
	 * @return the ImageData
	 */
	public static ImageData toImage (Image image) {
		if (image == null) {
			return null;
		}
		int width, height;

		int[] pixelsARGB;
		width = image.getWidth (null);
		height = image.getHeight (null);
		pixelsARGB = new int [width * height];
		PixelGrabber pg = new PixelGrabber (image, 0, 0, width, height, pixelsARGB, 0, width);
		try {
			pg.grabPixels ();
		}
		catch (InterruptedException e) {
			return null;
		}

		ByteBuffer buffer = ByteBuffer.allocateDirect (pixelsARGB.length * 4);
		buffer.rewind ();
		int p, r, g, b, a;
		for (int i = 0; i < pixelsARGB.length; i++) {
			p = pixelsARGB[i];
			a = (p >> 24) & 0xFF; // get pixel bytes in ARGB order
			r = (p >> 16) & 0xFF;
			g = (p >> 8) & 0xFF;
			b = p & 0xFF;

			buffer.put ((byte) r);
			buffer.put ((byte) g);
			buffer.put ((byte) b);
			buffer.put ((byte) a);
		}

		return new ImageData (null, width, height, buffer, true);
	}


	// public static void clearAllCached() {
	// System.out.println (cachedImages.size ());
	// if (cachedImages != null) {
	// Iterator<String> itImages = cachedImages.keySet ().iterator ();
	// ArrayList<String> alImages = new ArrayList<String> ();
	// while (itImages.hasNext ()) {
	// String sAux = itImages.next ();
	// if (sAux != null) {
	// alImages.add (sAux);
	// }
	// }
	//
	// for (int i = 0; i < alImages.size (); i++) {
	// ImageData id = cachedImages.get (alImages.get (i));
	// if (id instanceof TextureData) {
	// deleteTexture ((TextureData) id);
	// }
	// }
	// cachedImages.clear ();
	// }
	// clearCachedAlphas ();
	// }

	public static void clearCachedAlphas () {
		if (cachedTextureAlphas != null) {
			cachedTextureAlphas.clear ();
		}
	}


	/**
	 * Obtenemos la parte alpha del tile pasado
	 * 
	 * @param tile
	 * @return
	 */
	public static boolean[][] generateAlpha (Tile tile) {
		String sFileName = Towns.getPropertiesString (PropertyFile.PROPERTY_FILE_GRAPHICS, "[" + tile.getIniHeader () + "]TEXTURE_FILE"); //$NON-NLS-1$ //$NON-NLS-2$
		return generateAlpha (tile, tile.getTileWidth (), tile.getTileHeight (), sFileName);
	}


	public static boolean[][] generateAlpha (Tile tile, int width, int height) {
		String sFileName = Towns.getPropertiesString (PropertyFile.PROPERTY_FILE_GRAPHICS, "[" + tile.getIniHeader () + "]TEXTURE_FILE"); //$NON-NLS-1$ //$NON-NLS-2$
		return generateAlpha (tile, width, height, sFileName);
	}


	/**
	 * Obtenemos la parte alpha del tile pasado
	 * 
	 * @param tile
	 * @param sFileName
	 * @return
	 */
	public static boolean[][] generateAlpha (Tile tile, String sFileName) {
		return generateAlpha (tile, tile.getTileWidth (), tile.getTileHeight (), sFileName);
	}


	public static boolean[][] generateAlpha (Tile tile, int width, int height, String sFilename) {
		boolean[][] alphaArray = new boolean [tile.getTileWidth ()] [tile.getTileHeight ()];
		boolean[][] storedAlpha = cachedTextureAlphas.get (sFilename);
		if (storedAlpha == null) {
			ImageData image = loadImage (sFilename);
			if (image == null) {
				return null;
			}
			storedAlpha = UtilsGL.createAlpha (image);
			cachedTextureAlphas.put (sFilename, storedAlpha);
		}

		if (storedAlpha.length != width || storedAlpha[0].length != height) {
			boolean[][] alphaStored = cachedTextureAlphas.get (sFilename);
			// A sheet can hold more than one pixel per game pixel
			int iDetail = Math.max (1, alphaStored.length / SHEET_SIZE);
			int iXIndex = Tile.TERRAIN_ICON_WIDTH * tile.getTileSetX ();
			int iYIndex = Tile.TERRAIN_ICON_HEIGHT * tile.getTileSetY ();
			for (int x = 0; x < tile.getTileWidth (); x++) {
				for (int y = 0; y < tile.getTileHeight (); y++) {
					alphaArray[x][y] = alphaStored[(iXIndex + x) * iDetail][(iYIndex + y) * iDetail];
				}
			}

		} else {
			alphaArray = storedAlpha;
		}

		return generateAlpha (alphaArray, width, height);

	}


	public static boolean[][] generateAlpha (boolean[][] alphaArray, int width, int height) {
		// Si llega aquí es que es un tamaño personalizado
		boolean[][] alphaPersonal = new boolean [width] [height];
		float relationW = (float) alphaArray.length / (float) width;
		float relationH = (float) alphaArray[0].length / (float) height;

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				alphaPersonal[x][y] = alphaArray[(int) (x * relationW)][(int) (y * relationH)];
			}
		}

		return alphaPersonal;
	}


	/**
	 * creates a mask from the given image data
	 * 
	 * @param imageData
	 * @return
	 */
	private static boolean[][] createAlpha (ImageData imageData) {
		boolean[][] alphaArray = new boolean [imageData.getWidth ()] [imageData.getHeight ()];
		final ByteBuffer imagePixels = imageData.getImagePixels ();

		imagePixels.rewind ();
		for (int y = 0; y < imageData.getHeight (); ++y) {
			for (int x = 0; x < imageData.getWidth (); ++x) {
				imagePixels.get ();
				imagePixels.get ();
				imagePixels.get ();
				alphaArray[x][y] = imagePixels.get () == 0; // RGB_A
			}
		}

		return alphaArray;
	}


	/**
	 * Cambia la textura si es necesario. Devuelve la textura seteada
	 * 
	 * @param iTexture
	 * @param iCurrentTexture
	 * @return la textura seteada
	 */
	public static int setTexture (Tile tile, int iCurrentTexture) {
		int iTexture = tile.getTextureID ();

		if (iTexture != iCurrentTexture) {
			UtilsGL.begin (iTexture);
		}

		return iTexture;
	}


	public static int setTexture (int iCurrentTexture, int iNewTexture) {
		if (iNewTexture != iCurrentTexture) {
			UtilsGL.begin (iNewTexture);
		}

		return iNewTexture;
	}


	/**
	 * Cambia la textura Y añade brillo
	 * 
	 * @param iTexture
	 * @return la textura seteada
	 */
	public static int setTextureBrightness (Tile tile, Cell cell, boolean transparency) {
		int iTexture = tile.getTextureID ();

		float fRed;
		if (cell.isLightRedFull ()) {
			fRed = 0.2f;
		} else if (cell.isLightRedHalf ()) {
			fRed = 0.1f;
		} else {
			fRed = 0.05f;
		}
		float fGreen;
		if (cell.isLightGreenFull ()) {
			fGreen = 0.2f;
		} else if (cell.isLightGreenHalf ()) {
			fGreen = 0.1f;
		} else {
			fGreen = 0.05f;
		}
		float fBlue;
		if (cell.isLightBlueFull ()) {
			fBlue = 0.2f;
		} else if (cell.isLightBlueHalf ()) {
			fBlue = 0.1f;
		} else {
			fBlue = 0.05f;
		}

		Renderer.begin (iTexture, Renderer.Tint.ADD);

		if (cell.isLight ()) {
			if (transparency) {
				setColor (fRed, fGreen, fBlue, MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed, fGreen, fBlue);
			}
		} else {
			GlobalEventData ged = Game.getWorld ().getGlobalEvents ();
			if (transparency) {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue (), MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue ());
			}
		}

		return iTexture;
	}


	/**
	 * Cambia la textura Y añade brillo
	 * 
	 * @param iTexture
	 * @return la textura seteada
	 */
	public static int setTextureBrightnessBright (Tile tile, Cell cell, boolean transparency) {
		int iTexture = tile.getTextureID ();

		float fRed;
		if (cell.isLightRedFull ()) {
			fRed = 0.2f;
		} else {
			fRed = 0.1f;
		}
		float fGreen;
		if (cell.isLightGreenFull ()) {
			fGreen = 0.2f;
		} else {
			fGreen = 0.1f;
		}
		float fBlue;
		if (cell.isLightBlueFull ()) {
			fBlue = 0.2f;
		} else {
			fBlue = 0.1f;
		}

		Renderer.begin (iTexture, Renderer.Tint.ADD);

		if (cell.isLight ()) {
			if (transparency) {
				setColor (fRed, fGreen, fBlue, MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed, fGreen, fBlue);
			}
		} else {
			GlobalEventData ged = Game.getWorld ().getGlobalEvents ();
			if (transparency) {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue (), MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue ());
			}
		}

		return iTexture;
	}


	public static void setColorGreen () {
		setColor (0.2f, 1f, 0.2f);
	}


	public static void setColorRed () {
		setColor (1f, 0.2f, 0.2f);
	}


	public static void unsetColor () {
		setColor (1, 1, 1);
	}


	public static int setTextureBrightnessDarker (Tile tile, Cell cell, boolean transparency) {
		int iTexture = tile.getTextureID ();

		float fRed;
		if (cell.isLightRedFull ()) {
			fRed = 0.15f;
		} else if (cell.isLightRedHalf ()) {
			fRed = 0.05f;
		} else {
			fRed = 0;
		}
		float fGreen;
		if (cell.isLightGreenFull ()) {
			fGreen = 0.15f;
		} else if (cell.isLightGreenHalf ()) {
			fGreen = 0.05f;
		} else {
			fGreen = 0;
		}
		float fBlue;
		if (cell.isLightBlueFull ()) {
			fBlue = 0.15f;
		} else if (cell.isLightBlueHalf ()) {
			fBlue = 0.05f;
		} else {
			fBlue = 0;
		}

		Renderer.begin (iTexture, Renderer.Tint.ADD);

		if (cell.isLight ()) {
			if (transparency) {
				setColor (fRed, fGreen, fBlue, MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed, fGreen, fBlue);
			}
		} else {
			GlobalEventData ged = Game.getWorld ().getGlobalEvents ();
			if (transparency) {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue (), MainPanel.TRANSPARENCY);
			} else {
				setColor (fRed + ged.getRed (), fGreen + ged.getGreen (), fBlue + ged.getBlue ());
			}
		}

		return iTexture;
	}


}
