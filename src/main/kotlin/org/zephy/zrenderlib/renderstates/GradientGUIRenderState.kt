package org.zephy.zrenderlib.renderstates

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.navigation.ScreenRectangle
import org.joml.Matrix3x2f

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//#elseif MC<26.4
//$$import com.mojang.renderpearl.api.pipeline.RenderPipeline
//#else
import net.minecraft.client.gui.GuiPipeline
//#endif

class GradientGUIRenderState(
    matrix: Matrix3x2f,
    vertices: FloatArray,
    val colors: IntArray,
    //#if MC<26.4
    //$$pipeline: RenderPipeline,
    //#else
    pipeline: GuiPipeline,
    //#endif
    scissorArea: ScreenRectangle?,
) : GUIRenderState(matrix, vertices, 0, pipeline, scissorArea) {
    override fun buildVertices(vertices: VertexConsumer) {
        for (i in colors.indices) {
            vertex(vertices, i).setColor(colors[i])
        }
    }
}
