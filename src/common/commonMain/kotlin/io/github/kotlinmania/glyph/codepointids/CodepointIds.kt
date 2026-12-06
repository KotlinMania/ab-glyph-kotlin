// port-lint: source codepoint_ids.rs
package io.github.kotlinmania.glyph.codepointids

import io.github.kotlinmania.glyph.glyph.GlyphId

public open class CodepointIdIter(
    public var inner: Any,
) : Iterable<Pair<GlyphId, Char>> {
    override fun iterator(): Iterator<Pair<GlyphId, Char>> = object : AbstractIterator<Pair<GlyphId, Char>>() {
        override fun computeNext() {
            when (val v = this@CodepointIdIter.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): Pair<GlyphId, Char>? = this.inner.next()

    public open fun fmt(f: StringBuilder) {
        f.append("CodepointIdIter")
    }

    public companion object
}
