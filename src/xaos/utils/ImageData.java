package xaos.utils;

import java.nio.ByteBuffer;


public class ImageData {

	private final String fileName;
	private final int width;
	private final int height;
	private final ByteBuffer imagePixels;
	private final boolean alpha;


	public ImageData (int width, int height, ByteBuffer imagePixels, boolean alpha) {
		this (null, width, height, imagePixels, alpha);
	}


	public ImageData (String fileName, int width, int height, ByteBuffer imagePixels, boolean alpha) {
		this.fileName = fileName;
		this.width = width;
		this.height = height;
		this.imagePixels = imagePixels;
		this.alpha = alpha;
	}


	public ImageData (TextureData textureData) {
		this.fileName = textureData.getFileName ();
		this.width = textureData.getWidth ();
		this.height = textureData.getHeight ();
		this.imagePixels = textureData.getImagePixels ();
		this.alpha = textureData.hasAlpha ();
	}


	public String getFileName () {
		return fileName;
	}


	public int getWidth () {
		return width;
	}


	public int getHeight () {
		return height;
	}


	/**
	 * @return true for 4 bytes (RGBA) per pixel, false for 3 (RGB)
	 */
	public boolean hasAlpha () {
		return alpha;
	}


	public ByteBuffer getImagePixels () {
		imagePixels.rewind ();
		imagePixels.limit (imagePixels.capacity ());
		return imagePixels;
	}


	public void clearPixels () {
		if (imagePixels != null) {
			imagePixels.clear ();
		}
	}
}
