// port-lint: source glyph.rs
package io.github.kotlinmania.glyph.glyph.v2

import io.github.kotlinmania.glyph.Point
import io.github.kotlinmania.glyph.glyph.GlyphImageFormat

/**
 * A pre-rendered image of a glyph, usually used for emojis or other glyphs
 * that can't be represented only using an outline.
 */
public open class GlyphImage(
    /**
     * Offset of the image from the normal origin (top at the baseline plus
     * ascent), measured in pixels at the image's current scale.
     */
    public var origin: Point,
    /**
     * Image width.
     *
     * It doesn't guarantee that this value is the same as set in the `data` in the case of
     * [GlyphImageFormat.Png] format.
     */
    public var width: UShort,
    /**
     * Image height.
     *
     * It doesn't guarantee that this value is the same as set in the `data` in the case of
     * [GlyphImageFormat.Png] format.
     */
    public var height: UShort,
    /**
     * Pixels per em of the selected strike.
     */
    public var pixelsPerEm: UShort,
    /**
     * Raw image data, see [`format`](GlyphImageFormat).
     */
    public var data: List<UByte>,
    /**
     * Format of the raw [`data`](Self.data).
     */
    public var format: GlyphImageFormat,
) {
    public open fun clone(): GlyphImage = GlyphImage(origin, width, height, pixelsPerEm, data, format)

    public companion object
}
