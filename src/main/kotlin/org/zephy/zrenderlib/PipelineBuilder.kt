package org.zephy.zrenderlib

import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import java.util.IdentityHashMap
import java.util.Optional

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.ColorTargetState
//$$import com.mojang.blaze3d.pipeline.DepthStencilState
//$$import com.mojang.blaze3d.GpuFormat
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//$$import com.mojang.blaze3d.pipeline.BlendFunction
//#elseif MC<26.4
//$$import com.mojang.renderpearl.api.pipeline.ColorTargetState
//$$import com.mojang.renderpearl.api.pipeline.DepthStencilState
//$$import com.mojang.renderpearl.api.GpuFormat
//$$import com.mojang.renderpearl.api.pipeline.RenderPipeline
//$$import com.mojang.renderpearl.api.pipeline.BlendFunction
//#else
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.BlendFunction
//#endif

class PipelineBuilder private constructor(
    private val drawMode: DrawMode,
    private val vertexFormat: VertexFormat,
    private val snippet: RenderSnippet,
) {
    private data class State(
        val location: String?,
        val cull: Boolean?,
        val depth: Optional<DepthStencilState>,
        val blend: Optional<BlendFunction>,
        val layering: LayeringTransform?,
        val drawMode: DrawMode,
        val vertexFormat: VertexFormat,
        val snippet: RenderSnippet,
        val textureIdentifier: Identifier?,
    ) {
        val name: String get() = "${location ?: "custom"}_${Integer.toHexString(hashCode())}"
    }

    private var cull: Boolean? = null
    private var depthTestFunction: Optional<DepthStencilState> = Optional.empty()
    private var blendFunction: Optional<BlendFunction> = Optional.empty()
    private var layering: LayeringTransform? = null
    private var textureIdentifier: Identifier? = null
    private var location: String? = null

    fun enableBlend() = setBlendFunction(BlendFunction.TRANSLUCENT)

    fun disableBlend() = apply {
        blendFunction = Optional.empty()
    }

    fun enableCull() = apply {
        cull = true
    }

    fun disableCull() = apply {
        cull = false
    }

    fun enableDepth() = setDepthTestFunction(DepthStencilState.DEFAULT)

    fun disableDepth() = setDepthTestFunction(RenderUtils.getDepthTestFunctionFromInt(0x207)) // GL_ALWAYS

    fun setLocation(newValue: String?) = apply {
        location = newValue
    }

    fun setLayering(newValue: LayeringTransform?) = apply {
        layering = newValue
    }

    fun setTexture(newValue: Identifier?) = apply {
        textureIdentifier = newValue
    }

    fun setDepthTestFunction(newValue: DepthStencilState?) = apply {
        depthTestFunction = Optional.ofNullable(newValue)
    }

    fun setBlendFunction(newValue: BlendFunction) = apply {
        blendFunction = Optional.of(newValue)
    }

    internal fun applyRenderUtilsState() = apply {
        RenderUtils.cullOverride?.let { cull = it }
        RenderUtils.depthOverride?.let { depthTestFunction = Optional.of(it) }
        RenderUtils.blendOverride?.let { blendFunction = it }
    }

    fun build(): RenderPipeline = pipeline(state())

    fun layer(): RenderType {
        val state = state()
        return layers.getOrPut(state) {
            val pipe = pipeline(state)
            val fullName = "${ZRenderLib.MOD_ID}/custom/layers/${state.name}"
            //#if MC<26.4
            //$$val setup = RenderSetup.builder(pipe)
            //#else
            val setup = RenderSetup.nonOitBuilder(pipe)
            //#endif
            state.textureIdentifier?.let { setup.withTexture("Sampler0", it) }
            state.layering?.let { setup.setLayeringTransform(it) }
            val renderType = RenderType.create(fullName, setup.createRenderSetup())
            if (state.textureIdentifier == null) {
                untexturedMeta[renderType] = LayerMeta(fullName, pipe, state.layering ?: LayeringTransform.NO_LAYERING)
            }
            renderType
        }
    }

    private fun state() = State(
        location, cull, depthTestFunction, blendFunction, layering,
        drawMode, vertexFormat, snippet, textureIdentifier,
    )

    override fun toString(): String =
        "PipelineBuilder[location=$location, cull=$cull, depth=$depthTestFunction, blend=$blendFunction, " +
            "layering=$layering, drawMode=${drawMode.name}, vertexFormat=${vertexFormat.name}, snippet=${snippet.name}, " +
            "textureIdentifier=$textureIdentifier]"

    internal class LayerMeta(
        val name: String,
        val pipeline: RenderPipeline,
        val layering: LayeringTransform,
    )

    companion object {
        private val layers = HashMap<State, RenderType>()
        private val pipelines = HashMap<State, RenderPipeline>()
        private val untexturedMeta = IdentityHashMap<RenderType, LayerMeta>()

        internal fun untexturedMeta(layer: RenderType): LayerMeta? = untexturedMeta[layer]

        @JvmStatic
        @JvmOverloads
        fun begin(
            drawMode: DrawMode = DrawMode.QUADS,
            vertexFormat: VertexFormat = VertexFormat.POSITION_COLOR,
            snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
        ) = PipelineBuilder(drawMode, vertexFormat, snippet)

        private fun pipeline(state: State): RenderPipeline = pipelines.getOrPut(state) {
            val builder = RenderPipeline
                .builder(state.snippet.toMC())
                .withLocation("${ZRenderLib.MOD_ID}/custom/pipelines/${state.name}")
                .withVertexBinding(0, state.vertexFormat.toMC())
                .withPrimitiveTopology(state.drawMode.toMC())
                //#if MC<26.4
                //$$.withColorTargetState(0, ColorTargetState(state.blend, GpuFormat.RGBA8_UNORM, 15))
                //#else
                .withColorTargetState(0, ColorTargetState(state.blend, ColorTargetState.WRITE_ALL))
                //#endif
                .withDepthStencilState(state.depth)
            state.cull?.let(builder::withCull)
            builder.build()
        }
    }
}
