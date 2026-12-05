package org.zephy.zrenderlib

import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import java.util.Optional

//#if MC<26.3
//$$import com.mojang.blaze3d.textures.GpuTexture
//$$import com.mojang.blaze3d.pipeline.ColorTargetState
//$$import com.mojang.blaze3d.pipeline.DepthStencilState
//$$import com.mojang.blaze3d.GpuFormat
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//$$import com.mojang.blaze3d.pipeline.BlendFunction
//#else
import com.mojang.renderpearl.api.textures.GpuTexture
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.GpuFormat
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.BlendFunction
//#endif

object PipelineBuilder {
    private val layerList = mutableMapOf<String, RenderType>()
    private val pipelineList = mutableMapOf<String, RenderPipeline>()
    private var cull: Boolean? = null

    private var depthTestFunction: Optional<DepthStencilState> = Optional.empty()
    private var blendFunction: Optional<BlendFunction> = Optional.empty()

    private var layering: LayeringTransform? = null
    private var texture: GpuTexture? = null

    private var textureIdentifier: Identifier? = null
    private var drawMode = DrawMode.QUADS
    private var vertexFormat = VertexFormat.POSITION_COLOR
    private var snippet = RenderSnippet.POSITION_COLOR_SNIPPET
    private var location: String? = null
    private var bufferSize: Int? = null

    @JvmStatic
    @JvmOverloads
    fun begin(
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ) = apply {
        this.drawMode = drawMode
        this.vertexFormat = vertexFormat
        this.snippet = snippet
    }

    @JvmStatic
    fun enableBlend() = apply {
        setBlendFunction(BlendFunction.TRANSLUCENT)
    }

    @JvmStatic
    fun disableBlend() = apply {
        blendFunction = Optional.empty()
    }

    @JvmStatic
    fun enableCull() = apply {
        cull = true
    }

    @JvmStatic
    fun disableCull() = apply {
        cull = false
    }

    @JvmStatic
    fun enableDepth() = apply {
        RenderUtils.depthFunc(RenderUtils.getDepthTestFunctionFromInt(0x203)) // LEQUAL_DEPTH_TEST, LESS_THAN_OR_EQUAL
    }

    @JvmStatic
    fun disableDepth() = apply {
        RenderUtils.depthFunc(RenderUtils.getDepthTestFunctionFromInt(0x207)) // NO_DEPTH_TEST, ALWAYS_PASS
    }

    @JvmStatic
    fun setLocation(newValue: String?) = apply {
        location = newValue
    }

    @JvmStatic
    fun setLayering(newValue: LayeringTransform?) = apply {
        layering = newValue
    }

    @JvmStatic
    fun setLineWidth(newValue: Float?) = apply {
    }

    @JvmStatic
    fun setTexture(newValue: Identifier?) = apply {
        textureIdentifier = newValue
    }
    @JvmStatic
    fun setTexture(newValue: GpuTexture?) = apply {
        texture = newValue
    }

    @JvmStatic
    fun setDepthTestFunction(newValue: DepthStencilState?) = apply {
        depthTestFunction = Optional.ofNullable(newValue)
    }

    @JvmStatic
    fun setBlendFunction(newValue: BlendFunction) = apply {
        blendFunction = Optional.of(newValue)
    }

    @JvmStatic
    fun setBufferSize(size: Int) = apply {
        bufferSize = size
    }

    @JvmStatic
    fun build(): RenderPipeline {
        try {
            if (pipelineList.containsKey(state())) return pipelineList[state()]!!

            val basePipeline = RenderPipeline
                .builder(snippet.toMC())
                .withLocation("${ZRenderLib.MOD_ID}/custom/pipelines/${location ?: hashCode()}")
                .withVertexBinding(0, vertexFormat.toMC())
                .withPrimitiveTopology(drawMode.toMC())

            basePipeline.withColorTargetState(0, ColorTargetState(blendFunction, GpuFormat.RGBA8_UNORM, 15))

            cull?.let {
                basePipeline.withCull(cull!!)
            }

            basePipeline.withDepthStencilState(depthTestFunction)

            val pipeline = basePipeline.build()
            pipelineList[state()] = pipeline

            return pipeline
        } finally {
            reset()
        }
    }

    @JvmStatic
    fun layer(): RenderType {
        try {
            if (layerList.containsKey(state())) return layerList[state()]!!

            val layerBuilder = RenderSetup.builder(build())

            if (textureIdentifier != null) {
                layerBuilder.withTexture("${ZRenderLib.MOD_ID}/custom/textures/${location ?: hashCode()}", textureIdentifier!!)
            }

            if (layering != null) {
                layerBuilder.setLayeringTransform(layering!!)
            }

            if (blendFunction.isPresent) {
                layerBuilder.sortOnUpload()
            }

            val layer = createRenderLayer(
                "${ZRenderLib.MOD_ID}/custom/layers/${location ?: hashCode()}",
                layerBuilder.createRenderSetup(),
            )

            layerList[state()] = layer
            return layer
        } finally {
            reset()
        }
    }

    private fun createRenderLayer(name: String, renderSetup: RenderSetup) =
        RenderType::class.java.declaredMethods.first {
            it.returnType == RenderType::class.java && it.parameterTypes.contentEquals(arrayOf(
                String::class.java,
                RenderSetup::class.java,
            ))
        }.apply { isAccessible = true }.invoke(null, name, renderSetup) as RenderType

    @JvmStatic
    private fun reset() {
        cull = null
        depthTestFunction = Optional.empty()
        blendFunction = Optional.empty()
        layering = null
        textureIdentifier = null
        drawMode = DrawMode.QUADS
        vertexFormat = VertexFormat.POSITION_COLOR
        snippet = RenderSnippet.POSITION_COLOR_SNIPPET
        location = null
        bufferSize = null
        texture = null
    }

    @JvmStatic
    fun state(): String {
        return (
            "PipelineBuilder[" +
                "location=$location, " +
                "cull=$cull, " +
                "depth=$depthTestFunction, " +
                "blend=$blendFunction, " +
                "layering=$layering, " +
                "drawMode=${drawMode.name}, " +
                "vertexFormat=${vertexFormat.name}, " +
                "snippet=${snippet.name}, " +
                "textureIdentifier=${textureIdentifier}, " +
                "bufferSize=${bufferSize}, " +
                "texture=${texture}" +
            "]"
        )
    }
}
