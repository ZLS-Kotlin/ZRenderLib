package org.zephy.zrenderlib

import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier
import java.util.Optional

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.DepthStencilState
//$$import com.mojang.blaze3d.pipeline.BlendFunction
//#else
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.BlendFunction
//#endif

object RenderLayers {
    private enum class Kind(val normal: () -> PipelineBuilder, val esp: () -> PipelineBuilder) {
        LINES({ RenderPipelines.LINES() }, { RenderPipelines.LINES_ESP() }),
        QUADS({ RenderPipelines.QUADS() }, { RenderPipelines.QUADS_ESP() }),
        TRIANGLES({ RenderPipelines.TRIANGLES() }, { RenderPipelines.TRIANGLES_ESP() }),
        TRIANGLE_STRIP({ RenderPipelines.TRIANGLE_STRIP() }, { RenderPipelines.TRIANGLE_STRIP_ESP() }),
        TRIANGLE_FAN({ RenderPipelines.TRIANGLE_FAN() }, { RenderPipelines.TRIANGLE_FAN_ESP() }),
        ;

        val normalLayer by lazy(LazyThreadSafetyMode.NONE) { normal().layer() }
        val espLayer by lazy(LazyThreadSafetyMode.NONE) { esp().layer() }
    }

    private data class LayerKey(
        val kind: Kind,
        val disableDepth: Boolean,
        val cull: Boolean?,
        val depth: DepthStencilState?,
        val blend: Optional<BlendFunction>?,
    )
    private val resolved = HashMap<LayerKey, RenderType>()

    private fun resolve(kind: Kind, disableDepth: Boolean): RenderType {
        if (!RenderUtils.hasStateOverrides()) return if (disableDepth) kind.espLayer else kind.normalLayer
        val key = LayerKey(kind, disableDepth, RenderUtils.cullOverride, RenderUtils.depthOverride, RenderUtils.blendOverride)
        return resolved.getOrPut(key) {
            val builder = if (disableDepth) kind.esp() else kind.normal()
            builder.applyRenderUtilsState()
            if (disableDepth) builder.disableDepth()
            builder.layer()
        }
    }

    internal fun lines(disableDepth: Boolean) = resolve(Kind.LINES, disableDepth)
    internal fun quads(disableDepth: Boolean) = resolve(Kind.QUADS, disableDepth)
    internal fun triangles(disableDepth: Boolean) = resolve(Kind.TRIANGLES, disableDepth)
    internal fun triangleStrip(disableDepth: Boolean) = resolve(Kind.TRIANGLE_STRIP, disableDepth)
    internal fun triangleFan(disableDepth: Boolean) = resolve(Kind.TRIANGLE_FAN, disableDepth)

    @JvmStatic
    @JvmOverloads
    fun getPipelineBuilder(
        drawMode: DrawMode,
        vertexFormat: VertexFormat? = null,
    ): PipelineBuilder = when (drawMode) {
        DrawMode.LINES -> if (vertexFormat != null) RenderPipelines.LINES(drawMode, vertexFormat) else RenderPipelines.LINES(drawMode)
        DrawMode.LINE_STRIP -> if (vertexFormat != null) RenderPipelines.LINE_STRIP(drawMode, vertexFormat) else RenderPipelines.LINE_STRIP(drawMode)
        DrawMode.TRIANGLES -> if (vertexFormat != null) RenderPipelines.TRIANGLES(drawMode, vertexFormat) else RenderPipelines.TRIANGLES(drawMode)
        DrawMode.TRIANGLE_STRIP -> if (vertexFormat != null) RenderPipelines.TRIANGLE_STRIP(drawMode, vertexFormat) else RenderPipelines.TRIANGLE_STRIP(drawMode)
        DrawMode.TRIANGLE_FAN -> if (vertexFormat != null) RenderPipelines.TRIANGLE_FAN(drawMode, vertexFormat) else RenderPipelines.TRIANGLE_FAN(drawMode)
        DrawMode.QUADS -> if (vertexFormat != null) RenderPipelines.QUADS(drawMode, vertexFormat) else RenderPipelines.QUADS(drawMode)
    }

    @JvmStatic
    @JvmOverloads
    fun getRenderLayer(
        drawMode: DrawMode,
        vertexFormat: VertexFormat? = null,
    ): RenderType = getPipelineBuilder(drawMode, vertexFormat).layer()

    @JvmStatic
    @JvmOverloads
    fun LINES(
        drawMode: DrawMode = DrawMode.LINES,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
        snippet: RenderSnippet = RenderSnippet.LINES_SNIPPET,
    ): RenderType = RenderPipelines.LINES(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun LINES_ESP(
        drawMode: DrawMode = DrawMode.LINES,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
        snippet: RenderSnippet = RenderSnippet.LINES_SNIPPET,
    ): RenderType = RenderPipelines.LINES_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun LINE_STRIP(
        drawMode: DrawMode = DrawMode.LINE_STRIP,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
        snippet: RenderSnippet = RenderSnippet.LINES_SNIPPET,
    ): RenderType = RenderPipelines.LINE_STRIP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun LINE_STRIP_ESP(
        drawMode: DrawMode = DrawMode.LINE_STRIP,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
        snippet: RenderSnippet = RenderSnippet.LINES_SNIPPET,
    ): RenderType = RenderPipelines.LINE_STRIP_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLES(
        drawMode: DrawMode = DrawMode.TRIANGLES,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLES(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLES_ESP(
        drawMode: DrawMode = DrawMode.TRIANGLES,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLES_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLE_STRIP(
        drawMode: DrawMode = DrawMode.TRIANGLE_STRIP,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLE_STRIP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLE_STRIP_ESP(
        drawMode: DrawMode = DrawMode.TRIANGLE_STRIP,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLE_STRIP_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLE_FAN(
        drawMode: DrawMode = DrawMode.TRIANGLE_FAN,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLE_FAN(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TRIANGLE_FAN_ESP(
        drawMode: DrawMode = DrawMode.TRIANGLE_FAN,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TRIANGLE_FAN_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun QUADS(
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.QUADS(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun QUADS_ESP(
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.QUADS_ESP(drawMode, vertexFormat, snippet).layer()

    @JvmStatic
    @JvmOverloads
    fun TEXTURED_QUADS(
        textureIdentifier: Identifier,
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: VertexFormat = VertexFormat.POSITION_TEXTURE_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_TEX_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TEXTURED_QUADS(drawMode, vertexFormat, snippet).setTexture(textureIdentifier).layer()

    @JvmStatic
    @JvmOverloads
    fun TEXTURED_QUADS_ESP(
        textureIdentifier: Identifier,
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: VertexFormat = VertexFormat.POSITION_TEXTURE_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_TEX_COLOR_SNIPPET,
    ): RenderType = RenderPipelines.TEXTURED_QUADS_ESP(drawMode, vertexFormat, snippet).setTexture(textureIdentifier).layer()
}
