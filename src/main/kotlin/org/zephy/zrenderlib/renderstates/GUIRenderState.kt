package org.zephy.zrenderlib.renderstates

import kotlin.math.ceil
import kotlin.math.floor
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import org.joml.Matrix3x2f

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//#elseif MC<26.4
//$$import com.mojang.renderpearl.api.pipeline.RenderPipeline
//#else
import net.minecraft.client.gui.GuiPipeline
//#endif

open class GUIRenderState(
    val matrix: Matrix3x2f,
    val vertices: FloatArray,
    val color: Int,
    //#if MC<26.4
    //$$val pipeline: RenderPipeline,
    //#else
    val pipeline: GuiPipeline,
    //#endif
    val scissorArea: ScreenRectangle?,
) : GuiElementRenderState {
    private val bounds = computeBounds()

    override fun buildVertices(vertices: VertexConsumer) {
        for (i in 0 until this.vertices.size / 2) {
            vertex(vertices, i).setColor(color)
        }
    }

    protected fun vertex(consumer: VertexConsumer, index: Int): VertexConsumer {
        val x = vertices[index * 2]
        val y = vertices[index * 2 + 1]
        return consumer.addVertex(
            matrix.m00() * x + matrix.m10() * y + matrix.m20(),
            matrix.m01() * x + matrix.m11() * y + matrix.m21(),
            0f,
        )
    }

    //#if MC<26.4
    //$$override fun pipeline(): RenderPipeline = pipeline
    //#else
    override fun pipeline(): GuiPipeline = pipeline
    //#endif
    override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
    override fun scissorArea(): ScreenRectangle? = scissorArea
    override fun bounds(): ScreenRectangle? = bounds

    private fun computeBounds(): ScreenRectangle? {
        if (vertices.isEmpty()) return null

        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        for (i in vertices.indices step 2) {
            minX = minOf(minX, vertices[i])
            maxX = maxOf(maxX, vertices[i])
            minY = minOf(minY, vertices[i + 1])
            maxY = maxOf(maxY, vertices[i + 1])
        }

        val left = floor(minX).toInt()
        val top = floor(minY).toInt()
        val rect = ScreenRectangle(
            left,
            top,
            maxOf(ceil(maxX).toInt() - left, 1),
            maxOf(ceil(maxY).toInt() - top, 1),
        ).transformMaxBounds(matrix)

        return scissorArea?.intersection(rect) ?: rect
    }
}
