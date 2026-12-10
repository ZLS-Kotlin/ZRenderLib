package org.zephy.zrenderlib.renderstates

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.navigation.ScreenRectangle
import org.joml.Matrix3x2f

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//#else
import com.mojang.renderpearl.api.pipeline.RenderPipeline
//#endif

class GradientGUIRenderState(
    matrix: Matrix3x2f,
    vertices: FloatArray,
    val colors: IntArray,
    pipeline: RenderPipeline,
    scissorArea: ScreenRectangle?,
) : GUIRenderState(matrix, vertices, 0, pipeline, scissorArea) {
    override fun buildVertices(vertices: VertexConsumer) {
        for (i in colors.indices) {
            vertex(vertices, i).setColor(colors[i])
        }
    }
}
