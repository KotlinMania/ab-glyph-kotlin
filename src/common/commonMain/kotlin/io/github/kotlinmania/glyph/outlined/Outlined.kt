// port-lint: source outlined.rs
package io.github.kotlinmania.glyph.outlined

import io.github.kotlinmania.glyph.Point
import io.github.kotlinmania.glyph.glyph.Glyph
import io.github.kotlinmania.glyph.scale.PxScaleFactor
import io.github.kotlinmania.rustlang.core.cmp.max
import io.github.kotlinmania.rustlang.core.cmp.min
import io.github.kotlinmania.rustlang.core.intrinsics.kmCeilf32
import io.github.kotlinmania.rustlang.core.intrinsics.kmFloorf32

/**
 * A "raw" collection of outline curves for a glyph, unscaled & unpositioned.
 */
public open class Outline(
    /**
     * Unscaled bounding box.
     */
    public var bounds: Rect,
    /**
     * Unscaled & unpositioned outline curves.
     */
    public var curves: List<OutlineCurve>,
) {
    public open fun clone(): Outline = Outline(bounds, curves)

    /**
     * Convert unscaled bounds into pixel bounds at a given scale & position.
     *
     * See [OutlinedGlyph.pxBounds].
     */
    public open fun pxBounds(scaleFactor: PxScaleFactor, position: Point): Rect {
        val min = this.bounds.min
        val max = this.bounds.max
        // Use subpixel fraction in floor/ceil rounding to eliminate rounding error
        // from identical subpixel positions
        val (xTrunc, xFract) = Pair(position.x.trunc(), position.x.fract())
        val (yTrunc, yFract) = Pair(position.y.trunc(), position.y.fract())
        return Rect(min = point(kmFloorf32((min.x * scaleFactor.horizontal + xFract)) + xTrunc, kmFloorf32((min.y * -scaleFactor.vertical + yFract)) + yTrunc), max = point(kmCeilf32((max.x * scaleFactor.horizontal + xFract)) + xTrunc, kmCeilf32((max.y * -scaleFactor.vertical + yFract)) + yTrunc))
    }

    public companion object
}

/**
 * A glyph that has been outlined at a scale & position.
 */
public open class OutlinedGlyph(
    public var glyph: Glyph,
    // Pixel scale bounds.
    public var pxBounds: Rect,
    // Scale factor
    public var scaleFactor: PxScaleFactor,
    // Raw outline
    public var outline: Outline,
) : AsRef<Glyph> {
    public open fun clone(): OutlinedGlyph = OutlinedGlyph(glyph, pxBounds, scaleFactor, outline)

    /**
     * Glyph info.
     */
    public open fun glyph(): Glyph = this.glyph

    public open fun bounds(): Rect = this.pxBounds()

    /**
     * Conservative whole number pixel bounding box for this glyph outline.
     * The returned rect is exactly large enough to [Self.draw] into.
     *
     * The rect holds bounding coordinates in the same coordinate space as the [Glyph.position].
     *
     * Note: These bounds depend on the glyph outline. That outline is *not* necessarily bound
     *       by the layout/`glyphBounds()` bounds.
     * * The min.x bound may be greater or smaller than the [Glyph.position] x.
     *   E.g. if a glyph at position x=0 has an outline going off to the left a bit, min.x will be negative.
     * * The max.x bound may be greater/smaller than the `position.x + hAdvance`.
     * * The min.y bound may be greater/smaller than the `position.y - ascent`.
     * * The max.y bound may be greater/smaller than the `position.y - descent`.
     *
     * Pixel bounds coordinates should not be used for layout logic.
     */
    public open fun pxBounds(): Rect = this.pxBounds

    /**
     * Draw this glyph outline using a pixel & coverage handling function.
     *
     * The callback will be called for each `(x, y)` pixel coordinate inside the bounds
     * with a coverage value indicating how much the glyph covered that pixel.
     *
     * A coverage value of `0.0` means the pixel is totally uncovered by the glyph.
     * A value of `1.0` or greater means fully covered.
     */
    public open fun draw(o: (UInt, UInt, Float) -> Unit) {
        val hFactor = this.scaleFactor.horizontal
        val vFactor = -this.scaleFactor.vertical
        val offset = this.glyph.position - this.pxBounds.min
        val (w, h) = Pair(this.pxBounds.width().toInt(), this.pxBounds.height().toInt())
        val scaleUp = { param0 -> point(x * hFactor, y * vFactor) }
        this.outline.curves.fold(Rasterizer.new(w, h), { rasterizer, curve -> when (curve) {
            is OutlineCurve.Line -> {
                val (p0, p1) = curve
                // eprintln("r.drawLine((:?), (:?));",
                // scaleUp(p0) + offset, scaleUp(p1) + offset);
                rasterizer.drawLine(scaleUp(p0) + offset, scaleUp(p1) + offset)
                rasterizer
            }
            is OutlineCurve.Quad -> {
                val (p01, p11, p2) = curve
                // eprintln("r.drawQuad((:?), (:?), (:?));",
                // scaleUp(p0) + offset, scaleUp(p1) + offset, scaleUp(p2) + offset);
                rasterizer.drawQuad(scaleUp(p01) + offset, scaleUp(p11) + offset, scaleUp(p2) + offset)
                rasterizer
            }
            is OutlineCurve.Cubic -> {
                val (p02, p12, p21, p3) = curve
                // eprintln("r.drawCubic((:?), (:?), (:?), (:?));",
                // scaleUp(p0) + offset, scaleUp(p1) + offset, scaleUp(p2) + offset, scaleUp(p3) + offset);
                rasterizer.drawCubic(scaleUp(p02) + offset, scaleUp(p12) + offset, scaleUp(p21) + offset, scaleUp(p3) + offset)
                rasterizer
            }
        } }).forEachPixel2d(o)
    }

    public open fun asRef(): Glyph = this.glyph()

    public companion object {
        /**
         * Constructs an `OutlinedGlyph` from the source `Glyph`, pixel bounds
         * & relatively positioned outline curves.
         */
        public fun new(glyph: Glyph, outline: Outline, scaleFactor: PxScaleFactor): OutlinedGlyph {
            // work this out now as it'll usually be used more than once
            val pxBounds = outline.pxBounds(scaleFactor, glyph.position)
            return OutlinedGlyph(glyph = glyph, pxBounds = pxBounds, scaleFactor = scaleFactor, outline = outline)
        }
    }
}

/**
 * Glyph outline primitives.
 */
public sealed class OutlineCurve {
    /**
     * Straight line from `.0` to `.1`.
     */
    public data class Line(public var field0: Point, public var field1: Point) : OutlineCurve()
    /**
     * Quadratic Bézier curve from `.0` to `.2` using `.1` as the control.
     */
    public data class Quad(public var field0: Point, public var field1: Point, public var field2: Point) : OutlineCurve()
    /**
     * Cubic Bézier curve from `.0` to `.3` using `.1` as the control at the beginning of the
     * curve and `.2` at the end of the curve.
     */
    public data class Cubic(public var field0: Point, public var field1: Point, public var field2: Point, public var field3: Point) : OutlineCurve()
}

/**
 * A rectangle, with top-left corner at `min`, and bottom-right corner at `max`.
 */
public open class Rect(
    public var min: Point,
    public var max: Point,
) {
    public open fun clone(): Rect = Rect(min, max)

    public open fun width(): Float = this.max.x - this.min.x

    public open fun height(): Float = this.max.y - this.min.y

    public companion object
}
