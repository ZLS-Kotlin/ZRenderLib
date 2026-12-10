package org.zephy.zrenderlib.renderstates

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

class TexturedGUIRenderState(
    matrix: Matrix3x2f,
    vertices: FloatArray,
    val uvs: FloatArray,
    color: Int,
    //#if MC<26.4
    //$$pipeline: RenderPipeline,
    //#else
    pipeline: GuiPipeline,
    //#endif
    scissorArea: ScreenRectangle?,
    val textureSetup: TextureSetup,
) : GUIRenderState(matrix, vertices, color, pipeline, scissorArea) {
    override fun buildVertices(vertices: VertexConsumer) {
        for (i in 0 until this.vertices.size / 2) {
            vertex(vertices, i).setColor(color).setUv(uvs[i * 2], uvs[i * 2 + 1])
        }
    }

    override fun textureSetup(): TextureSetup = textureSetup
}
