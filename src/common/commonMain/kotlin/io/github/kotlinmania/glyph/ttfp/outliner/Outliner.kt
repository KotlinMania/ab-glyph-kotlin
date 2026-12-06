// port-lint: source ttfp/outliner.rs
package io.github.kotlinmania.glyph.ttfp.outliner

import io.github.kotlinmania.glyph.Point
import io.github.kotlinmania.glyph.outlined.OutlineCurve

public open class OutlineCurveBuilder(
    public var last: Point,
    public var lastMove: Point?,
    public var outline: MutableList<OutlineCurve>,
) : OutlineBuilder {
    public open fun takeOutline(): List<OutlineCurve> {
        // some font glyphs implicitly close, e.g. Cantarell-VF.otf
        OutlineBuilder.close(this)
        return this.outline
    }

    public open fun moveTo(x: Float, y: Float) {
        // eprintln("M (x) (y)");
        this.last = point(x, y)
        this.lastMove = this.last
    }

    public open fun lineTo(x1: Float, y1: Float) {
        // eprintln("L (x1) (y1)");
        val p1 = point(x1, y1)
        this.outline.add(OutlineCurve.Line(this.last, p1))
        this.last = p1
    }

    public open fun quadTo(x1: Float, y1: Float, x2: Float, y2: Float) {
        // eprintln("Q (x1) (y1)");
        val p1 = point(x1, y1)
        val p2 = point(x2, y2)
        this.outline.add(OutlineCurve.Quad(this.last, p1, p2))
        this.last = p2
    }

    public open fun curveTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        // eprintln("C (x1) (y1) (x3) (y3)");
        val p1 = point(x1, y1)
        val p2 = point(x2, y2)
        val p3 = point(x3, y3)
        this.outline.add(OutlineCurve.Cubic(this.last, p1, p2, p3))
        this.last = p3
    }

    public open fun close() {
        // eprintln("Z");
        when (val matchVal = this.lastMove.also { this.lastMove = null }) {
            null -> {}
            else -> {
                val m = matchVal
                this.outline.add(OutlineCurve.Line(this.last, m))
            }
        }
    }

    public companion object
}
