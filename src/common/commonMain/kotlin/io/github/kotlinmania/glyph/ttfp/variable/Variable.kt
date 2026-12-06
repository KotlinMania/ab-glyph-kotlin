// port-lint: source ttfp/variable.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.glyph.ttfp.variable

import io.github.kotlinmania.glyph.ttfp.FontRef
import io.github.kotlinmania.glyph.ttfp.FontVec
import io.github.kotlinmania.glyph.variable.VariationAxis

public fun FontRef.setVariation(axis: UByteArray, value: Float): Boolean {
    val tag = ttfp.Tag.fromBytes(axis)
    // Note remove existence check in next breaking version
    val exists = this.value.asFaceRef().variationAxes().intoIter().any({ axis1 -> axis1.tag == tag })
    if (exists) {
        this.value.setVariation(tag, value)
    }
    return exists
}

public fun FontRef.variations(): List<VariationAxis> = variations(this.value.asFaceRef())

public fun FontVec.setVariation(axis: UByteArray, value: Float): Boolean = this.value.setVariation(ttfp.Tag.fromBytes(axis), value) != null

public fun FontVec.variations(): List<VariationAxis> = variations(this.value.asFaceRef())

public fun variations(face: ttfp.Face): List<VariationAxis> =
    face.variationAxes().intoIter().map({ axis ->
        val name =
            face.names().intoIter().findMap({ n ->
                if (n.nameId == axis.nameId) {
                    n.toString()
                } else {
                    null
                }
            })
        val name1 = null
        VariationAxis(tag = axis.tag.toBytes(), name = name1, minValue = axis.minValue, defaultValue = axis.defValue, maxValue = axis.maxValue, hidden = axis.hidden)
    }).toMutableList()
