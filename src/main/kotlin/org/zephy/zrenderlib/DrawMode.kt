package org.zephy.zrenderlib

//#if MC<26.3
//$$import com.mojang.blaze3d.PrimitiveTopology
//#else
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//#endif

enum class DrawMode(private val mcValue: PrimitiveTopology) {
    LINES(PrimitiveTopology.LINES),
    LINE_STRIP(PrimitiveTopology.DEBUG_LINE_STRIP),
    TRIANGLES(PrimitiveTopology.TRIANGLES),
    TRIANGLE_STRIP(PrimitiveTopology.TRIANGLE_STRIP),
    TRIANGLE_FAN(PrimitiveTopology.TRIANGLE_FAN),
    QUADS(PrimitiveTopology.QUADS),
    ;

    fun toMC() = mcValue

    companion object {
        @JvmStatic
        fun fromMC(
            mcValue: PrimitiveTopology
        ) = entries.first { it.mcValue == mcValue }
    }
}
