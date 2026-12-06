// port-lint: source nostd_float.rs
package io.github.kotlinmania.glyph.nostdfloat

import io.github.kotlinmania.rustlang.core.intrinsics.kmTruncf32

/**
 * Basic required float operations.
 */
public interface FloatExt<T> {
    public fun floor(): T

    public fun ceil(): T

    public fun round(): T

    public fun trunc(): T

    public fun fract(): T
}

public fun Float.floor(): Float = floorf(this)

public fun Float.ceil(): Float = ceilf(this)

public fun Float.round(): Float = roundf(this)

public fun Float.trunc(): Float = truncf(this)

public fun Float.fract(): Float = this - kmTruncf32(this)
