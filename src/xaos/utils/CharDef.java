package xaos.utils;

/**
 * A character of the font. Sizes are in game pixels, texture coordinates go
 * from 0 to 1.
 */
public final class CharDef {

    /** Where the image starts, from the pen position and the top of the line */
    float xOffset;
    float yOffset;
    /** Size of the image */
    float width;
    float height;
    /** Distance to the next character */
    float xAdvance;

    /** Location in the font texture */
    float texX0;
    float texY0;
    float texX1;
    float texY1;
}
