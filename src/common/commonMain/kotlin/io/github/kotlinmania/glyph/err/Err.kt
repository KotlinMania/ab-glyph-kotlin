// port-lint: source err.rs
package io.github.kotlinmania.glyph.err

import io.github.kotlinmania.rustlang.core.error.Error

/**
 * Invalid font data error.
 */
public open class InvalidFont : Error {
    public open fun clone(): InvalidFont = InvalidFont()

    public open fun fmt(f: StringBuilder) {
        f.append("InvalidFont")
    }

    public companion object
}
