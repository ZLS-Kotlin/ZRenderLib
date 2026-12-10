package org.zephy.zrenderlib

import java.awt.Color
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.ceil
import kotlin.math.floor
import org.zephy.zcore.ZCore
import org.zephy.zrenderlib.VertexFormat as ZVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.Component
import org.joml.Quaternionf
import java.util.IdentityHashMap
import net.minecraft.client.renderer.rendertype.PreparedRenderType
import org.joml.Vector3f
import java.util.Optional
import net.minecraft.network.chat.Style
import net.minecraft.client.Camera
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.client.gui.navigation.ScreenRectangle
import org.joml.Matrix3x2fStack
import org.joml.Matrix3x2f
import org.joml.Matrix4f
import net.minecraft.client.renderer.state.gui.BlitRenderState
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.gui.GuiGraphicsExtractor
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.StagedVertexBuffer
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.resources.Identifier

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.BlendFunction
//$$import com.mojang.blaze3d.textures.GpuTextureView
//$$import com.mojang.blaze3d.pipeline.DepthStencilState
//$$import com.mojang.blaze3d.platform.CompareOp
//$$import com.mojang.blaze3d.platform.BlendFactor
//$$import com.mojang.blaze3d.PrimitiveTopology
//$$import com.mojang.blaze3d.textures.AddressMode
//$$import com.mojang.blaze3d.textures.FilterMode
//#elseif MC<26.4
//$$import com.mojang.renderpearl.api.textures.AddressMode
//$$import com.mojang.renderpearl.api.textures.FilterMode
//$$import com.mojang.blaze3d.systems.ScissorState
//$$import com.mojang.renderpearl.api.pipeline.BlendFunction
//$$import com.mojang.renderpearl.api.commands.RenderPass
//$$import net.minecraft.client.renderer.DynamicGpuData
//$$import net.minecraft.client.renderer.rendertype.LayeringTransform
//$$import org.joml.Vector4f
//$$import org.joml.Vector4fc
//$$import java.util.OptionalDouble
//$$import com.mojang.renderpearl.api.commands.CommandEncoder
//$$import com.mojang.renderpearl.api.textures.GpuTextureView
//$$import com.mojang.renderpearl.api.pipeline.DepthStencilState
//$$import com.mojang.renderpearl.api.pipeline.CompareOp
//$$import com.mojang.renderpearl.api.pipeline.BlendFactor
//$$import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//#else
import com.mojang.renderpearl.api.textures.AddressMode
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.commands.RenderPass
import net.minecraft.client.renderer.DynamicGpuData
import net.minecraft.client.renderer.rendertype.LayeringTransform
import org.joml.Vector4f
import org.joml.Vector4fc
import java.util.OptionalDouble
import com.mojang.renderpearl.api.commands.CommandEncoder
import com.mojang.renderpearl.api.textures.GpuTextureView
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.BlendFactor
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//#endif

//#if MC<26.4
//$$import net.minecraft.client.renderer.RenderPipelines
//#else
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.RenderPassLayouts
//#endif

object RenderUtils {
    @JvmStatic
    var partialTicks = 0f

    var viewMatrix: Matrix4f = Matrix4f()
        private set

    @JvmStatic
    fun getRenderManager() = ZRenderLib.getMinecraft().levelRenderer

    @JvmField
    val screen = ScreenWrapper()

    @JvmStatic
    fun getTextRenderer(): net.minecraft.client.gui.Font = ZRenderLib.getMinecraft().font

    @JvmField
    var colorized: Long? = null

    private var vertexColor = 0
    private var hasVertexColor = false
    private var began = false
    private var cameraX = 0.0
    private var cameraY = 0.0
    private var cameraZ = 0.0

    lateinit var matrixStack: UMatrixStack
    private val matrixStackStack = ArrayDeque<UMatrixStack>()
    internal var matrixPushCounter = 0

    @JvmStatic
    fun setMatrixStack(stack: UMatrixStack) = apply {
        matrixStack = stack
    }
    @JvmStatic
    fun setMatrixStack(stack: PoseStack) = apply {
        matrixStack = UMatrixStack(stack)
    }
    @JvmStatic
    fun setMatrixStackInternal(stack: PoseStack) = apply {
        viewMatrix = Matrix4f(RenderSystem.getModelViewStack())
        val copy = PoseStack()
        copy.mulPose(viewMatrix)
        matrixStack = UMatrixStack(copy)
    }
    @JvmStatic
    fun setMatrixStack(stack: Matrix3x2fStack) = apply {
        matrixStack = UMatrixStack(stack)
    }

    @JvmStatic
    fun getCamera(): Camera {
        return ZRenderLib.getMinecraft().gameRenderer.mainCamera()
    }

    @JvmStatic
    fun getCameraPos(): Vec3 {
        return getCameraPos(getCamera())
    }
    @JvmStatic
    fun getCameraPos(camera: Camera): Vec3 {
        return camera.position()
    }

    private var renderLayer: RenderType? = null
    private var instance: VertexConsumer? = null
    //#if MC>=26.3
    var activeRenderPass: RenderPass? = null
        private set
    private var activePassState: ActivePass? = null
    //#endif

    private class PendingDraw(val layer: RenderType, val draw: StagedVertexBuffer.Draw)
    private val pendingDraws = ArrayList<PendingDraw>()
    private val mergeableDraws = IdentityHashMap<RenderType, StagedVertexBuffer.Draw>()
    private val preparedLayers = IdentityHashMap<RenderType, PreparedRenderType>()
    //#if MC>=26.3
    private val whiteColorModulator = Vector4f(1f, 1f, 1f, 1f)
    private val zeroModelOffset = Vector3f()
    private val identityTextureMatrix = Matrix4f()
    private val seenPendingLayers = IdentityHashMap<RenderType, Boolean>()
    private val batchLayerings = ArrayList<LayeringTransform>(4)
    private val batchUntexturedLayers = ArrayList<RenderType>(8)
    private val batchUntexturedMetas = ArrayList<PipelineBuilder.LayerMeta>(8)
    private var batchLayeringIndices = IntArray(16)
    private val batchOtherLayers = ArrayList<RenderType>(4)
    //#endif
    private var batchDepth = 0

    private fun stagedVertexBuffer() = ZRenderLib.getMinecraft().gameRenderer.renderBuffers().stagedVertexBuffer()

    internal fun appendDraw(layer: RenderType, merge: Boolean): StagedVertexBuffer.Draw {
        if (merge) {
            mergeableDraws[layer]?.let { return it }
        } else {
            mergeableDraws.clear()
        }

        val topology = layer.primitiveTopology()
        val draw = stagedVertexBuffer().appendDraw(layer.format(), topology)
        pendingDraws.add(PendingDraw(layer, draw))
        if (merge && (topology == PrimitiveTopology.LINES || topology == PrimitiveTopology.TRIANGLES || topology == PrimitiveTopology.QUADS)) {
            mergeableDraws[layer] = draw
        }
        return draw
    }

    internal fun vertexConsumer(draw: StagedVertexBuffer.Draw): VertexConsumer = stagedVertexBuffer().getVertexBuilder(draw)

    internal fun vertexConsumer(layer: RenderType, merge: Boolean): VertexConsumer = vertexConsumer(appendDraw(layer, merge))

    internal fun submit() {
        //#if MC<26.3
        //$$if (batchDepth == 0) flush()
        //#else
        if (batchDepth == 0 || activeRenderPass != null) flush()
        //#endif
    }

    @JvmStatic
    fun flush() {
        if (pendingDraws.isEmpty()) return
        instance = null
        val buffer = stagedVertexBuffer()
        try {
            buffer.upload()
            //#if MC<26.3
            //$$for (pending in pendingDraws) {
            //$$    val executeInfo = buffer.getExecuteInfo(pending.draw) ?: continue
            //$$    prepared(pending.layer).drawFromBuffer(executeInfo)
            //$$}
            //#else
            preparePendingLayers()
            val pass = activeRenderPass
            if (pass != null) {
                drawPending(buffer, pass)
            } else {
                val mainTarget = ZRenderLib.getMinecraft().gameRenderer.mainRenderTarget()
                val colorTextureView = mainTarget.colorTextureView
                if (colorTextureView != null) {
                    val encoder = RenderSystem.getDevice().createCommandEncoder()
                    //#if MC<26.4
                    //$$val newPass = encoder.createRenderPass(
                    //$$    { "${ZRenderLib.MOD_ID} world draws" },
                    //$$    colorTextureView, Optional.empty(), mainTarget.depthTextureView, OptionalDouble.empty(),
                    //$$)
                    //#else
                    val depthView = mainTarget.depthTextureView
                    val newPass = if (depthView != null) {
                        encoder.createRenderPass(
                            { "${ZRenderLib.MOD_ID} world draws" },
                            RenderPassLayouts.COLOR_DEPTH,
                            colorTextureView, Optional.empty(), depthView, OptionalDouble.empty(),
                        )
                    } else {
                        encoder.createRenderPass(
                            { "${ZRenderLib.MOD_ID} world draws" },
                            RenderPassLayouts.COLOR_ONLY,
                            colorTextureView, Optional.empty(),
                        )
                    }
                    //#endif
                    newPass.use { newPass ->
                        RenderSystem.bindDefaultUniforms(newPass)
                        drawPending(buffer, newPass)
                    }
                }
            }
            //#endif
        } finally {
            buffer.endDraw()
            pendingDraws.clear()
            mergeableDraws.clear()
            preparedLayers.clear()
        }
    }

    //#if MC>=26.3
    private fun preparePendingLayers() {
        var untexturedCount = 0
        for (i in pendingDraws.indices) {
            val layer = pendingDraws[i].layer
            if (seenPendingLayers.put(layer, true) != null) continue
            val meta = PipelineBuilder.untexturedMeta(layer)
            if (meta != null) {
                var layeringIdx = -1
                for ([j, element] in batchLayerings.withIndex()) {
                    if (element === meta.layering) {
                        layeringIdx = j
                        break
                    }
                }
                if (layeringIdx < 0) {
                    layeringIdx = batchLayerings.size
                    batchLayerings.add(meta.layering)
                }
                if (untexturedCount >= batchLayeringIndices.size) {
                    batchLayeringIndices = batchLayeringIndices.copyOf(batchLayeringIndices.size * 2)
                }
                batchUntexturedLayers.add(layer)
                batchUntexturedMetas.add(meta)
                batchLayeringIndices[untexturedCount++] = layeringIdx
            } else {
                batchOtherLayers.add(layer)
            }
        }

        try {
            if (untexturedCount > 0) {
                //#if MC<26.4
                //$$val scissor = ScissorState(RenderSystem.getScissorStateForRenderTypeDraws())
                //#endif
                val transforms = Array(batchLayerings.size) { idx ->
                    val mv = RenderSystem.getModelViewMatrixCopy()
                    batchLayerings[idx].modifier?.accept(mv)
                    DynamicGpuData.Transform(mv, whiteColorModulator, zeroModelOffset, identityTextureMatrix)
                }
                val slices = RenderSystem.getDynamicUniforms().writeTransforms(*transforms)
                for (i in 0 until untexturedCount) {
                    val meta = batchUntexturedMetas[i]
                    //#if MC<26.4
                    //$$preparedLayers[batchUntexturedLayers[i]] = PreparedRenderType(
                    //$$    meta.name,
                    //$$    meta.pipeline,
                    //$$    null,
                    //$$    slices[batchLayeringIndices[i]],
                    //$$    scissor,
                    //$$    emptyList(),
                    //$$)
                    //#else
                    preparedLayers[batchUntexturedLayers[i]] = PreparedRenderType(
                        meta.name,
                        { _ -> meta.pipeline },
                        slices[batchLayeringIndices[i]],
                        emptyList(),
                    )
                    //#endif
                }
            }
            for (i in batchOtherLayers.indices) {
                val layer = batchOtherLayers[i]
                preparedLayers[layer] = layer.prepare()
            }
        } finally {
            seenPendingLayers.clear()
            batchLayerings.clear()
            batchUntexturedLayers.clear()
            batchUntexturedMetas.clear()
            batchOtherLayers.clear()
        }
    }

    private fun drawPending(buffer: StagedVertexBuffer, pass: RenderPass) {
        for (pending in pendingDraws) {
            val executeInfo = buffer.getExecuteInfo(pending.draw) ?: continue
            prepared(pending.layer).drawFromBuffer(executeInfo, pass)
        }
    }
    //#endif

    private fun prepared(layer: RenderType): PreparedRenderType = preparedLayers.getOrPut(layer) { layer.prepare() }

    fun beginRenderLayer(renderLayer: RenderType) = apply {
        this.renderLayer = renderLayer
        instance = vertexConsumer(renderLayer, merge = false)
    }
    private val positionScratch = Vector3f()
    private fun posInternal(stack: UMatrixStack, x: Float, y: Float, z: Float) = apply {
        val position = stack.peek().model.transformPosition(x, y, z, positionScratch)
        instance?.addVertex(position.x, position.y, position.z)
    }
    private fun texInternal(u: Float, v: Float) = apply {
        instance?.setUv(u, v)
    }
    private val normalScratch = Vector3f()
    private fun normInternal(stack: UMatrixStack, x: Float, y: Float, z: Float) = apply {
        val normal = stack.peek().normal.transform(x, y, z, normalScratch)
        instance?.setNormal(normal.x, normal.y, normal.z)
    }
    private fun overlayInternal(u: Int, v: Int) = apply {
        instance?.setUv1(u, v)
    }
    private fun lightInternal(u: Int, v: Int) = apply {
        instance?.setUv2(u, v)
    }
    private fun colorInternal(red: Float, green: Float, blue: Float, alpha: Float) = apply {
        instance?.setColor(red, green, blue, alpha)
    }
    private fun lineWidthInternal(width: Float) = apply {
        instance?.setLineWidth(width)
    }

    private val textureSampler by lazy(LazyThreadSafetyMode.NONE) {
        RenderSystem.getSamplerCache().getSampler(
            AddressMode.CLAMP_TO_EDGE,
            AddressMode.CLAMP_TO_EDGE,
            FilterMode.NEAREST,
            FilterMode.NEAREST,
            false,
        )
    }

    fun drawTexture(context: GuiGraphicsExtractor, texture: TemporaryTextureAllocator.TextureAllocation) {
        val scale = 1f / ZRenderLib.getMinecraft().window.guiScale.toFloat()
        context.guiRenderState.addGuiElement(
            BlitRenderState(
                //#if MC<26.4
                //$$RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                //#else
                GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA,
                //#endif
                TextureSetup.singleTexture(texture.textureView, textureSampler),
                Matrix3x2f(context.pose()).scale(scale, scale),
                0, 0, texture.width, texture.height,
                0f, 1f, 1f, 0f,
                -1,
                context.scissorStack.peek(),
            )
        )
    }

    @JvmField val BLACK = RenderColor(0, 0, 0, 255).getLong()

    @JvmField val DARK_BLUE = RenderColor(0, 0, 190, 255).getLong()

    @JvmField val DARK_GREEN = RenderColor(0, 190, 0, 255).getLong()

    @JvmField val DARK_AQUA = RenderColor(0, 190, 190, 255).getLong()

    @JvmField val DARK_RED = RenderColor(190, 0, 0, 255).getLong()

    @JvmField val DARK_PURPLE = RenderColor(190, 0, 190, 255).getLong()

    @JvmField val GOLD = RenderColor(217, 163, 52, 255).getLong()

    @JvmField val GRAY = RenderColor(190, 190, 190, 255).getLong()

    @JvmField val DARK_GRAY = RenderColor(63, 63, 63, 255).getLong()

    @JvmField val BLUE = RenderColor(63, 63, 254, 255).getLong()

    @JvmField val GREEN = RenderColor(63, 254, 63, 255).getLong()

    @JvmField val AQUA = RenderColor(63, 254, 254, 255).getLong()

    @JvmField val RED = RenderColor(254, 63, 63, 255).getLong()

    @JvmField val LIGHT_PURPLE = RenderColor(254, 63, 254, 255).getLong()

    @JvmField val YELLOW = RenderColor(254, 254, 63, 255).getLong()

    @JvmField val WHITE = RenderColor(255, 255, 255, 255).getLong()

    @JvmStatic
    fun color(color: Int): Long = when (color) {
        0 -> BLACK
        1 -> DARK_BLUE
        2 -> DARK_GREEN
        3 -> DARK_AQUA
        4 -> DARK_RED
        5 -> DARK_PURPLE
        6 -> GOLD
        7 -> GRAY
        8 -> DARK_GRAY
        9 -> BLUE
        10 -> GREEN
        11 -> AQUA
        12 -> RED
        13 -> LIGHT_PURPLE
        14 -> YELLOW
        else -> WHITE
    }

    @JvmStatic
    fun colorInt(color: Long): Int = color.toInt()

    @JvmStatic
    fun rgbaToArgb(color: Long): Int {
        val rgba = color.toInt()
        return (rgba ushr 8) or (rgba shl 24)
    }

    @JvmStatic
    fun getFormattedTextFromString(text: String): Component = Component.literal(addColor(text))

    private class LruCache<K, V>(private val maxSize: Int) : LinkedHashMap<K, V>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?) = size > maxSize
    }
    private data class SplitKey(val text: Component, val maxWidth: Int)
    private data class StringSplitKey(val text: String, val maxWidth: Int)
    private val formattedCache = LruCache<String, Component>(512)
    private val stringWidthCache = LruCache<String, Int>(512)
    private val widthCache = LruCache<Component, Int>(512)
    private val splitCache = LruCache<SplitKey, TextLines>(512)
    private val stringSplitDefaultCache = LruCache<String, TextLines>(512)
    private val stringSplitCache = LruCache<StringSplitKey, TextLines>(512)

    private inline fun <T> onRenderThread(crossinline block: () -> T): T =
        if (ZRenderLib.getMinecraft().isSameThread) block() else ZCore.synchronizedTask { block() }

    @JvmStatic
    fun getStringWidth(text: Component): Int {
        return onRenderThread {
            widthCache.getOrPut(text) {
                //#if MC<26.3
                //$$getTextRenderer().width(text)
                //#else
                suspendRenderPass {
                    getTextRenderer().width(text)
                }
                //#endif
            }
        }
    }

    @JvmStatic
    fun getStringWidth(text: String): Int {
        return onRenderThread {
            stringWidthCache.getOrPut(text) { getStringWidth(cachedFormattedText(text)) }
        }
    }

    internal fun cachedFormattedText(text: String): Component {
        return onRenderThread {
            formattedCache.getOrPut(text) { getFormattedTextFromString(text) }
        }
    }

    @JvmStatic
    fun baseStartDraw() = apply {
        pushMatrix()
            .disableCull()
            .enableBlend()
            .tryBlendFuncSeparate(
                770, // SRC_ALPHA
                771, // ONE_MINUS_SRC_ALPHA
                1,   // ONE
                0,   // ZERO
            )
    }
    @JvmStatic
    fun guiStartDraw() = apply {
        baseStartDraw()
    }

    @JvmStatic
    fun baseEndDraw() = apply {
        resetDrawState()
            .resetLineWidth()
            .resetColor()
            .popMatrix()
    }
    @JvmStatic
    fun guiEndDraw() = apply {
        baseEndDraw()
    }
    @JvmStatic
    fun worldEndDraw() = apply {
        baseEndDraw()
    }

    private fun _begin() = apply {
        colorized = null
        hasVertexColor = false
        began = true
        val cameraPos = getCameraPos()
        cameraX = cameraPos.x
        cameraY = cameraPos.y
        cameraZ = cameraPos.z
    }

    @JvmStatic
    fun begin(renderLayer: RenderType = RenderLayers.QUADS()) = apply {
        _begin()
        beginRenderLayer(renderLayer)
    }

    @JvmStatic
    fun begin(
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: ZVertexFormat = ZVertexFormat.POSITION_COLOR,
        snippet: RenderSnippet = RenderSnippet.POSITION_COLOR_SNIPPET,
    ) = apply {
        begin(
            PipelineBuilder.begin(drawMode, vertexFormat, snippet)
                .setTexture(shaderTexture)
                .applyRenderUtilsState()
                .layer()
        )
    }

    @JvmStatic
    fun begin(
        drawMode: DrawMode = DrawMode.QUADS,
        vertexFormat: ZVertexFormat = ZVertexFormat.POSITION_COLOR,
    ) = apply {
        begin(RenderLayers.getPipelineBuilder(drawMode, vertexFormat).applyRenderUtilsState().layer())
    }

    @JvmStatic
    fun draw(): RenderUtils = apply {
        if (!began) return this
        began = false
        instance = null
        submit()
    }

    @JvmStatic
    fun pos(x: Float, y: Float, z: Float, endVertex: Boolean = true) = apply {
        pos(x.toDouble(), y.toDouble(), z.toDouble(), endVertex)
    }
    @JvmStatic
    fun pos(x: Double, y: Double, z: Double, endVertex: Boolean = true) = apply {
        if (!began) begin()
        posInternal(matrixStack, (x - cameraX).toFloat(), (y - cameraY).toFloat(), (z - cameraZ).toFloat())
        if (hasVertexColor) instance?.setColor(vertexColor)
    }
    @JvmStatic
    fun posList(positions: List<Triple<Float, Float, Float>>) = apply {
        for (pos in positions) {
            pos(pos.first, pos.second, pos.third)
        }
    }
    @JvmStatic
    fun posList(positions: List<Pair<Float, Float>>, zPosition: Float) = apply {
        for (pos in positions) {
            pos(pos.first, pos.second, zPosition)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun cameraPos(x: Float, y: Float, z: Float = 0f, endVertex: Boolean = true) = apply {
        cameraPos(x.toDouble(), y.toDouble(), z.toDouble(), endVertex)
    }
    @JvmStatic
    @JvmOverloads
    fun cameraPos(x: Double, y: Double, z: Double = 0.0, endVertex: Boolean = true) = apply {
        if (!began) begin()
        pos(x + cameraX, y + cameraY, z + cameraZ, endVertex)
    }
    @JvmStatic
    fun cameraPosList(positions: List<Triple<Float, Float, Float>>) = apply {
        for ((first, second, third) in positions) {
            cameraPos(first, second, third)
        }
    }
    @JvmStatic
    fun cameraPosList(positions: List<Pair<Float, Float>>, zPosition: Float) = apply {
        for ((first, second) in positions) {
            cameraPos(first, second, zPosition)
        }
    }

    @JvmStatic
    fun endVertex() = apply {
    }

    @JvmStatic
    fun tex(u: Float, v: Float) = apply {
        texInternal(u, v)
    }
    @JvmStatic
    fun tex(u: Double, v: Double) = apply {
        texInternal(u.toFloat(), v.toFloat())
    }

    @JvmStatic
    fun normal(x: Float, y: Float, z: Float) = apply {
        normInternal(matrixStack, x, y, z)
    }
    @JvmStatic
    fun normal(x: Double, y: Double, z: Double) = apply {
        normInternal(matrixStack, x.toFloat(), y.toFloat(), z.toFloat())
    }
    @JvmStatic
    fun normal(vector: Vector3f?) = apply {
        vector?.let {
            normal(it.x, it.y, it.z)
        }
    }

    @JvmStatic
    fun overlay(u: Int, v: Int) = apply {
        overlayInternal(u, v)
    }

    @JvmStatic
    fun light(u: Int, v: Int) = apply {
        lightInternal(u, v)
    }

    @JvmStatic
    fun lineWidth(width: Float) = apply {
        lineWidthInternal(width)
    }

    @JvmStatic
    fun resetLineWidth() = apply {
        lineWidth(1f)
    }

    internal var cullOverride: Boolean? = null
        private set
    internal var depthOverride: DepthStencilState? = null
        private set
    internal var blendOverride: Optional<BlendFunction>? = null
        private set
    private var shaderTexture: Identifier? = null

    internal fun isDepthDisabled() = depthOverride?.depthTest() == CompareOp.ALWAYS_PASS

    internal fun hasStateOverrides() = cullOverride != null || depthOverride != null || blendOverride != null

    @JvmStatic
    fun resetDrawState() = apply {
        cullOverride = null
        depthOverride = null
        blendOverride = null
        shaderTexture = null
    }

    @JvmStatic
    fun enableCull() = apply {
        cullOverride = true
    }

    @JvmStatic
    fun disableCull() = apply {
        cullOverride = false
    }

    @JvmStatic
    fun enableDepth() = apply {
        depthOverride = DepthStencilState.DEFAULT
    }

    @JvmStatic
    fun disableDepth() = apply {
        depthOverride = getDepthTestFunctionFromInt(0x207) // GL_ALWAYS
    }

    @JvmStatic
    fun getDepthTestFunctionFromInt(value: Int): DepthStencilState {
        return when (value) {
            0x201 -> DepthStencilState(CompareOp.GREATER_THAN, true)          // GL_LESS
            0x202 -> DepthStencilState(CompareOp.EQUAL, true)                 // GL_EQUAL
            0x203 -> DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true) // GL_LEQUAL
            0x204 -> DepthStencilState(CompareOp.LESS_THAN, true)             // GL_GREATER
            0x207 -> DepthStencilState(CompareOp.ALWAYS_PASS, false)          // GL_ALWAYS
            else -> throw IllegalArgumentException("Invalid depth test function value: $value")
        }
    }

    @JvmStatic
    fun depthFunc(function: DepthStencilState) = apply {
        depthOverride = function
    }

    @JvmStatic
    fun depthFunc(depthFuncInt: Int) = apply {
        depthFunc(getDepthTestFunctionFromInt(depthFuncInt))
    }

    @JvmStatic
    fun depthMask(mask: Boolean) = apply {
        val current = depthOverride ?: DepthStencilState.DEFAULT
        depthOverride = DepthStencilState(current.depthTest(), mask)
    }

    @JvmStatic
    fun enableBlend() = apply {
        blendOverride = Optional.of(BlendFunction.TRANSLUCENT)
    }
    @JvmStatic
    fun disableBlend() = apply {
        blendOverride = Optional.empty()
    }

    @JvmStatic
    fun blendFunc(srcFactor: Int, dstFactor: Int) = apply {
        blendFunc(getBlendFactorFromInt(srcFactor), getBlendFactorFromInt(dstFactor))
    }

    @JvmStatic
    fun blendFunc(function: BlendFunction) = apply {
        blendOverride = Optional.of(function)
    }
    @JvmStatic
    fun blendFunc(srcFactor: BlendFactor, dstFactor: BlendFactor) = apply {
        blendFunc(BlendFunction(srcFactor, dstFactor))
    }

    @JvmStatic
    fun getBlendFactorFromInt(value: Int): BlendFactor {
        return when (value) {
            0 -> BlendFactor.ZERO
            1 -> BlendFactor.ONE
            768 -> BlendFactor.SRC_COLOR
            769 -> BlendFactor.ONE_MINUS_SRC_COLOR
            774 -> BlendFactor.DST_COLOR
            775 -> BlendFactor.ONE_MINUS_DST_COLOR
            32769 -> BlendFactor.CONSTANT_COLOR
            32770 -> BlendFactor.ONE_MINUS_CONSTANT_COLOR
            770 -> BlendFactor.SRC_ALPHA
            771 -> BlendFactor.ONE_MINUS_SRC_ALPHA
            772 -> BlendFactor.DST_ALPHA
            773 -> BlendFactor.ONE_MINUS_DST_ALPHA
            32771 -> BlendFactor.CONSTANT_ALPHA
            32772 -> BlendFactor.ONE_MINUS_CONSTANT_ALPHA
            776 -> BlendFactor.SRC_ALPHA_SATURATE
            else -> throw IllegalArgumentException("Invalid blend factor value: $value")
        }
    }

    @JvmStatic
    fun tryBlendFuncSeparate(
        sourceFactor: BlendFactor,
        destFactor: BlendFactor,
        sourceFactorAlpha: BlendFactor,
        destFactorAlpha: BlendFactor,
    ) = apply {
        blendFunc(BlendFunction(sourceFactor, destFactor, sourceFactorAlpha, destFactorAlpha))
    }

    @JvmStatic
    fun tryBlendFuncSeparate(
        sourceFactor: Int,
        destFactor: Int,
        sourceFactorAlpha: Int,
        destFactorAlpha: Int,
    ) = apply {
        tryBlendFuncSeparate(
            getBlendFactorFromInt(sourceFactor),
            getBlendFactorFromInt(destFactor),
            getBlendFactorFromInt(sourceFactorAlpha),
            getBlendFactorFromInt(destFactorAlpha),
        )
    }

    @JvmStatic
    fun setShaderTexture(texture: Identifier?) = apply {
        shaderTexture = texture
    }

    @JvmStatic
    fun setShaderTexture(textureImage: Image) = apply {
        shaderTexture = textureImage.getIdOrRegister()
    }

    @JvmStatic
    fun pushMatrix(stack: UMatrixStack = matrixStack) = apply {
        matrixPushCounter++
        matrixStackStack.addLast(stack)
        matrixStack = stack
        stack.push()
    }

    @JvmStatic
    fun popMatrix() = apply {
        matrixPushCounter--
        matrixStackStack.removeLast().pop()
        matrixStackStack.lastOrNull()?.let { matrixStack = it }
    }

    @JvmStatic
    @JvmOverloads
    fun translate(x: Float, y: Float, z: Float = 0.0F) = apply {
        matrixStack.translate(x, y, z)
    }
    @JvmStatic
    @JvmOverloads
    fun translate(x: Double, y: Double, z: Double = 0.0) = apply {
        translate(x.toFloat(), y.toFloat(), z.toFloat())
    }

    @JvmStatic
    @JvmOverloads
    fun scale(scaleX: Float, scaleY: Float = scaleX, scaleZ: Float = scaleX) = apply {
        matrixStack.scale(scaleX, scaleY, scaleZ)
    }
    @JvmStatic
    @JvmOverloads
    fun scale(scaleX: Double, scaleY: Double = scaleX, scaleZ: Double = scaleX) = apply {
        scale(scaleX.toFloat(), scaleY.toFloat(), scaleZ.toFloat())
    }

    @JvmStatic
    @JvmOverloads
    fun rotate(angle: Float, x: Float = 0f, y: Float = 0f, z: Float = 1f) = apply {
        matrixStack.rotate(angle, x, y, z)
    }
    @JvmStatic
    @JvmOverloads
    fun rotate(angle: Double, x: Double = 0.0, y: Double = 0.0, z: Double = 1.0) = apply {
        rotate(angle.toFloat(), x.toFloat(), y.toFloat(), z.toFloat())
    }

    @JvmStatic
    fun multiply(quaternion: Quaternionf) = apply {
        matrixStack.multiply(quaternion)
    }

    @JvmStatic
    fun enableScissor(
        drawContext: GuiGraphicsExtractor,
        scissorX: Double, scissorY: Double, scissorWidth: Double, scissorHeight: Double
    ) = apply {
        enableScissor(drawContext, scissorX.toFloat(), scissorY.toFloat(), scissorWidth.toFloat(), scissorHeight.toFloat())
    }

    @JvmStatic
    fun enableScissor(
        drawContext: GuiGraphicsExtractor,
        scissorX: Int, scissorY: Int, scissorWidth: Int, scissorHeight: Int
    ) = apply {
        enableScissor(drawContext, scissorX.toFloat(), scissorY.toFloat(), scissorWidth.toFloat(), scissorHeight.toFloat())
    }

    @JvmStatic
    fun enableScissor(
        drawContext: GuiGraphicsExtractor,
        scissorX: Float, scissorY: Float, scissorWidth: Float, scissorHeight: Float
    ) = apply {
        val x1 = floor(scissorX).toInt()
        val y1 = floor(scissorY).toInt()
        val x2 = ceil(scissorX + scissorWidth).toInt()
        val y2 = ceil(scissorY + scissorHeight).toInt()
        val area = ScreenRectangle(x1, y1, maxOf(x2 - x1, 0), maxOf(y2 - y1, 0))
        drawContext.scissorStack.push(area.transformAxisAligned(guiMatrix(drawContext)))
    }

    @JvmStatic
    fun disableScissor(
        drawContext: GuiGraphicsExtractor,
    ) = apply {
        drawContext.scissorStack.pop()
    }

    @JvmStatic
    fun colorizeRGBA(color: Long) = apply {
        val [r, g, b, a] = RenderColor.fromLongRGBA(color)
        colorize_255(r, g, b, a)
    }

    @JvmStatic
    fun colorizeARGB(color: Long) = apply {
        val [r, g, b, a] = RenderColor.fromLongARGB(color)
        colorize_255(r, g, b, a)
    }

    @JvmStatic
    @JvmOverloads
    fun colorize_01(r: Float, g: Float, b: Float, a: Float = 1f) = apply {
        val red = (r * 255f).coerceIn(0f, 255f).toInt()
        val green = (g * 255f).coerceIn(0f, 255f).toInt()
        val blue = (b * 255f).coerceIn(0f, 255f).toInt()
        val alpha = (a * 255f).coerceIn(0f, 255f).toInt()
        colorized = RenderColor(red, green, blue, alpha).getLong()
        vertexColor = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
        hasVertexColor = true
    }

    @JvmStatic
    fun colorize_255(r: Int, g: Int, b: Int, a: Int = 255) = apply {
        colorize_01(
            r.coerceIn(0, 255) / 255f,
            g.coerceIn(0, 255) / 255f,
            b.coerceIn(0, 255) / 255f,
            a.coerceIn(0, 255) / 255f,
        )
    }

    @JvmStatic
    @JvmOverloads
    fun color_01(r: Float, g: Float, b: Float, a: Float = 1f) = apply {
        colorInternal(r, g, b, a)
    }

    @JvmStatic
    @JvmOverloads
    fun color_255(r: Int, g: Int, b: Int, a: Int = 255) = apply {
        color_01(r / 255f, g / 255f, b / 255f, a / 255f)
    }

    @JvmStatic
    fun color(color: Color) = apply {
        color_255(color.red, color.green, color.blue, color.alpha)
    }

    @JvmStatic
    fun colorRGBA(color: Long) = apply {
        val [r, g, b, a] = RenderColor.fromLongRGBA(color).getIntComponentsRGBA()
        color_255(r, g, b, a)
    }

    @JvmStatic
    fun colorARGB(color: Long) = apply {
        val [r, g, b, a] = RenderColor.fromLongARGB(color)
        color_255(r, g, b, a)
    }

    @JvmStatic
    fun resetColor() = apply {
        colorize_01(1f, 1f, 1f, 1f)
    }

    @JvmStatic
    @JvmOverloads
    fun getRainbowColors(step: Float, speed: Float = 1f): IntArray {
        val red = ((sin(step / speed) + 0.75) * 170).toInt()
        val green = ((sin(step / speed + 2 * PI / 3) + 0.75) * 170).toInt()
        val blue = ((sin(step / speed + 4 * PI / 3) + 0.75) * 170).toInt()
        return intArrayOf(red, green, blue)
    }

    @JvmStatic
    @JvmOverloads
    fun getRainbow(step: Float, speed: Float = 1f): Long {
        val [r, g, b] = getRainbowColors(step, speed)
        return RenderColor(r, g, b).getLong()
    }

    @JvmStatic
    fun fixAlpha(color: Long): Long {
        val alpha = color ushr 24 and 255
        return if (alpha < 10) {
            (color and 0xFF_FF_FF) or 0xA_FF_FF_FF
        } else {
            color
        }
    }
    @JvmStatic
    @JvmOverloads
    fun getColor(r: Int, g: Int, b: Int, a: Int = 255): Long {
        return RenderColor(r, g, b, a).getLong()
    }
    @JvmStatic
    @JvmOverloads
    fun getColor(r: Float, g: Float, b: Float, a: Float = 255f): Long = getColor(
        r.toInt(), g.toInt(), b.toInt(), a.toInt()
    )

    @JvmStatic
    @JvmOverloads
    fun getColor0_1(r: Float, g: Float, b: Float, a: Float = 1f): Long {
        return getColor(
            (r.coerceIn(0f, 1f) * 255).toInt(),
            (g.coerceIn(0f, 1f) * 255).toInt(),
            (b.coerceIn(0f, 1f) * 255).toInt(),
            (a.coerceIn(0f, 1f) * 255).toInt(),
        )
    }

    @JvmStatic
    fun getColorRGBA(color: Long): FloatArray {
        val intColor = color.toInt()
        val r = ((intColor shr 24) and 0xFF).toFloat() / 255f
        val g = ((intColor shr 16) and 0xFF).toFloat() / 255f
        val b = ((intColor shr 8) and 0xFF).toFloat() / 255f
        val a = (intColor and 0xFF).toFloat() / 255f

        return floatArrayOf(
            r.coerceIn(0f, 1f),
            g.coerceIn(0f, 1f),
            b.coerceIn(0f, 1f),
            a.coerceIn(0f, 1f),
        )
    }

    @JvmStatic
    fun getARGBColorFromRGBAColor(color: Long): Long {
        return RenderColor.fromLongRGBA(color).getLongARGB()
    }

    fun Matrix3x2f.toMatrix4f(): Matrix4f = Matrix4f(
        m00(), m01(), 0f, 0f,
        m10(), m11(), 0f, 0f,
        0f, 0f, 1f, 0f,
        m20(), m21(), 0f, 1f
    )

    @JvmStatic
    fun guiMatrix(drawContext: GuiGraphicsExtractor): Matrix3x2f =
        if (::matrixStack.isInitialized) matrixStack.to3x2Joml() else Matrix3x2f(drawContext.pose())

    @JvmStatic
    fun getGUIMatrix(matrix: Matrix3x2f): Matrix4f {
        val newMatrix = matrix.toMatrix4f()
        return newMatrix
    }

    @JvmStatic
    fun addColor(message: String?): String = org.zephy.zcore.TextUtils.addColor(message)

    data class TextLines(
        val lines: List<Component>,
        val width: Float,
        val height: Float
    ) {
        internal var lineWidths: IntArray = IntArray(0)
    }

    @JvmStatic
    fun splitText(text: Component, maxWidth: Int): TextLines {
        return onRenderThread {
            splitCache.getOrPut(SplitKey(text, maxWidth)) { computeSplitText(text, maxWidth) }
        }
    }

    internal fun splitString(text: String, maxWidth: Int): TextLines {
        return onRenderThread {
            if (maxWidth == 512) {
                stringSplitDefaultCache.getOrPut(text) { computeSplitText(cachedFormattedText(text), maxWidth) }
            } else {
                stringSplitCache.getOrPut(StringSplitKey(text, maxWidth)) { computeSplitText(cachedFormattedText(text), maxWidth) }
            }
        }
    }

    private fun computeSplitText(text: Component, maxWidth: Int): TextLines {
        //#if MC<26.3
        //$$return computeSplitTextUnsuspended(text, maxWidth)
        //#else
        return suspendRenderPass { computeSplitTextUnsuspended(text, maxWidth) }
        //#endif
    }

    private fun containsNewline(text: Component): Boolean =
        //#if MC<26.4
        //$$text.visit { content -> if ('\n' in content) Optional.of(true) else Optional.empty() }.isPresent
        //#else
        text.visitUnbounded { content -> if ('\n' in content) Optional.of(true) else Optional.empty() }.isPresent
        //#endif

    private fun computeSplitTextUnsuspended(text: Component, maxWidth: Int): TextLines {
        val textRenderer = getTextRenderer()
        val textWidth = textRenderer.width(text)
        if (textWidth <= maxWidth && !containsNewline(text)) {
            return TextLines(listOf(text), textWidth.toFloat(), textRenderer.lineHeight.toFloat()).also {
                it.lineWidths = intArrayOf(textWidth)
            }
        }

        val wrappedLines = textRenderer.splitter.splitLines(text, maxWidth, Style.EMPTY)

        val textLines = wrappedLines.map { visitable ->
            val builder = Component.empty()
            //#if MC<26.4
            //$$visitable.visit({ style, content ->
            //#else
            visitable.visitUnbounded({ style, content ->
            //#endif
                builder.append(Component.literal(content).setStyle(style))
                Optional.empty<Unit>()
            }, Style.EMPTY)
            builder
        }

        val widths = IntArray(textLines.size)
        var maxLineWidth = 0
        for (i in textLines.indices) {
            val w = textRenderer.width(textLines[i])
            widths[i] = w
            if (w > maxLineWidth) maxLineWidth = w
        }
        val height = (textRenderer.lineHeight * textLines.size + (textLines.size - 1)).toFloat()
        return TextLines(textLines, maxLineWidth.toFloat(), height).also {
            it.lineWidths = widths
        }
    }

    fun blendColorsRGBA(color1: Long, color2: Long): RenderColor {
        return blendColorsRGBA(
            RenderColor.fromLongRGBA(color1),
            RenderColor.fromLongRGBA(color2)
        )
    }
    fun blendColorsRGBA(color1: RenderColor, color2: RenderColor): RenderColor {
        val [r1, g1, b1, a1] = color1.getIntComponentsRGBA()
        val [r2, g2, b2, a2] = color2.getIntComponentsRGBA()
        return RenderColor(
            (r1 + r2) / 2,
            (g1 + g2) / 2,
            (b1 + b2) / 2,
            (a1 + a2) / 2
        )
    }

    @JvmStatic
    fun isVisible(targetX: Float, targetY: Float, targetZ: Float): Boolean {
        return isVisible(targetX.toDouble(), targetY.toDouble(), targetZ.toDouble())
    }
    @JvmStatic
    fun isVisible(targetX: Double, targetY: Double, targetZ: Double): Boolean {
        val world = ZRenderLib.getMinecraft().level ?: return false
        val cameraEntity = getCamera().entity() ?: return false
        val result = world.clip(
            ClipContext(
                getCameraPos(),
                Vec3(targetX, targetY, targetZ),
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                cameraEntity,
            )
        )
        return result.type == HitResult.Type.MISS
    }

    val defaultRenderColor = RenderColor(255, 255, 255, 255)

    class RenderColor @JvmOverloads constructor(
        val r: Int,
        val g: Int,
        val b: Int,
        val a: Int = 255,
    ) {
        operator fun component1() = r
        operator fun component2() = g
        operator fun component3() = b
        operator fun component4() = a

        fun getLong(): Long = getLongRGBA()
        private fun Long.toColorInt(): Int = (this and 0xFFFFFFFFL).toInt()

        fun getIntRGBA(): Int = getLongRGBA().toColorInt()
        fun getIntComponentsRGBA(): IntArray = intArrayOf(r, g, b, a)
        fun getLongRGBA(): Long {
            return (
                (r.coerceIn(0, 255) shl 24) or
                (g.coerceIn(0, 255) shl 16) or
                (b.coerceIn(0, 255) shl 8) or
                a.coerceIn(0, 255)
            ).toLong() and 0xFFFFFFFFL
        }
        fun getRGBA(): FloatArray = floatArrayOf(
            r.coerceIn(0, 255) / 255f,
            g.coerceIn(0, 255) / 255f,
            b.coerceIn(0, 255) / 255f,
            a.coerceIn(0, 255) / 255f,
        )

        fun getIntARGB(): Int = getLongARGB().toColorInt()
        fun getIntComponentsARGB(): IntArray = intArrayOf(a, r, g, b)
        fun getLongARGB(): Long {
            return (
                (a.coerceIn(0, 255) shl 24) or
                (r.coerceIn(0, 255) shl 16) or
                (g.coerceIn(0, 255) shl 8) or
                b.coerceIn(0, 255)
            ).toLong() and 0xFFFFFFFFL
        }
        fun getARGB(): FloatArray = floatArrayOf(
            a.coerceIn(0, 255) / 255f,
            r.coerceIn(0, 255) / 255f,
            g.coerceIn(0, 255) / 255f,
            b.coerceIn(0, 255) / 255f,
        )

        fun getHex(): String {
            val hex = StringBuilder("")
            hex.append(r.coerceIn(0, 255).toString(16).padStart(2, '0'))
            hex.append(g.coerceIn(0, 255).toString(16).padStart(2, '0'))
            hex.append(b.coerceIn(0, 255).toString(16).padStart(2, '0'))
            return hex.toString().uppercase()
        }

        override fun toString(): String = "Color(r=$r, g=$g, b=$b, a=$a)"

        companion object {
            @JvmStatic
            fun fromHex(hex: String): RenderColor {
                val clean = hex.removePrefix("#")
                val len = if (clean.length == 8) 8 else 6
                val padded = clean.padStart(len, '0')
                return RenderColor(
                    Integer.parseInt(padded.substring(0, 2), 16),
                    Integer.parseInt(padded.substring(2, 4), 16),
                    Integer.parseInt(padded.substring(4, 6), 16),
                    if (len == 8) Integer.parseInt(padded.substring(6, 8), 16) else 255,
                )
            }

            @JvmStatic
            fun fromLongRGBA(color: Long): RenderColor {
                val c = color.toInt()
                return RenderColor((c ushr 24) and 0xFF, (c shr 16) and 0xFF, (c shr 8) and 0xFF, c and 0xFF)
            }

            @JvmStatic
            fun fromLongARGB(color: Long): RenderColor {
                val c = color.toInt()
                return RenderColor((c shr 16) and 0xFF, (c shr 8) and 0xFF, c and 0xFF, (c ushr 24) and 0xFF)
            }

            @JvmStatic
            fun fromIntArray(arr: IntArray): RenderColor = RenderColor(
                arr.getOrElse(0) { 255 },
                arr.getOrElse(1) { 255 },
                arr.getOrElse(2) { 255 },
                arr.getOrElse(3) { 255 },
            )

            @JvmStatic
            fun fromIntArrayARGB(arr: IntArray): RenderColor = RenderColor(
                arr.getOrElse(1) { 255 },
                arr.getOrElse(2) { 255 },
                arr.getOrElse(3) { 255 },
                arr.getOrElse(0) { 255 },
            )
        }
    }
    fun Long.toIntRGBA(): Int = RenderColor.fromLongRGBA(this).getIntRGBA()
    fun Long.toIntARGB(): Int = RenderColor.fromLongRGBA(this).getIntARGB()

    class TrigCache(segments: Int) {
        val cosTheta = FloatArray(segments * 2 + 1)
        val sinTheta = FloatArray(segments * 2 + 1)
        val cosPhi = FloatArray(segments + 1)
        val sinPhi = FloatArray(segments + 1)

        init {
            val thetaStep = 2.0 * Math.PI / (segments * 2)
            for (i in 0..(segments * 2)) {
                val angle = thetaStep * i
                cosTheta[i] = cos(angle).toFloat()
                sinTheta[i] = sin(angle).toFloat()
            }

            val phiStep = Math.PI / segments
            for (i in 0..segments) {
                val angle = phiStep * i
                cosPhi[i] = cos(angle).toFloat()
                sinPhi[i] = sin(angle).toFloat()
            }
        }
    }

    private val trigCaches = mutableMapOf<Int, TrigCache>()
    fun getTrigCache(segments: Int): TrigCache {
        return trigCaches.getOrPut(segments) { TrigCache(segments) }
    }

    const val FLAT_NONE = 0
    const val FLAT_TOP_LEFT = 1
    const val FLAT_TOP_RIGHT = 2
    const val FLAT_BOTTOM_LEFT = 4
    const val FLAT_BOTTOM_RIGHT = 8
    const val TOP_FLAT_CORNERS = FLAT_TOP_LEFT or FLAT_TOP_RIGHT
    const val BOTTOM_FLAT_CORNERS = FLAT_BOTTOM_LEFT or FLAT_BOTTOM_RIGHT
    const val LEFT_FLAT_CORNERS = FLAT_TOP_LEFT or FLAT_BOTTOM_LEFT
    const val RIGHT_FLAT_CORNERS = FLAT_TOP_RIGHT or FLAT_BOTTOM_RIGHT
    const val ALL_FLAT_CORNERS = TOP_FLAT_CORNERS or BOTTOM_FLAT_CORNERS

    fun getGradientColors(gradientDirection: GradientDirection, startColor: Long, endColor: Long): GradientColors {
        val startRGBA = RenderColor.fromLongRGBA(startColor).getLong()
        val endRGBA = RenderColor.fromLongRGBA(endColor).getLong()
        val blendedRGBA = blendColorsRGBA(startRGBA, endRGBA).getLong()
        return when (gradientDirection) {
            GradientDirection.TOP_TO_BOTTOM -> GradientColors(startRGBA, startRGBA, endRGBA, endRGBA)
            GradientDirection.BOTTOM_TO_TOP -> GradientColors(endRGBA, endRGBA, startRGBA, startRGBA)
            GradientDirection.LEFT_TO_RIGHT -> GradientColors(startRGBA, endRGBA, startRGBA, endRGBA)
            GradientDirection.RIGHT_TO_LEFT -> GradientColors(endRGBA, startRGBA, endRGBA, startRGBA)
            GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT -> GradientColors(
                topLeft = startRGBA,
                topRight = blendedRGBA,
                bottomLeft = blendedRGBA,
                bottomRight = endRGBA,
            )
            GradientDirection.TOP_RIGHT_TO_BOTTOM_LEFT -> GradientColors(
                topLeft = blendedRGBA,
                topRight = startRGBA,
                bottomLeft = endRGBA,
                bottomRight = blendedRGBA,
            )
            GradientDirection.BOTTOM_LEFT_TO_TOP_RIGHT -> GradientColors(
                topLeft = blendedRGBA,
                topRight = endRGBA,
                bottomLeft = startRGBA,
                bottomRight = blendedRGBA,
            )
            GradientDirection.BOTTOM_RIGHT_TO_TOP_LEFT -> GradientColors(
                topLeft = endRGBA,
                topRight = blendedRGBA,
                bottomLeft = blendedRGBA,
                bottomRight = startRGBA,
            )
        }
    }
    enum class GradientDirection {
        TOP_TO_BOTTOM,
        BOTTOM_TO_TOP,
        LEFT_TO_RIGHT,
        RIGHT_TO_LEFT,
        TOP_LEFT_TO_BOTTOM_RIGHT,
        TOP_RIGHT_TO_BOTTOM_LEFT,
        BOTTOM_LEFT_TO_TOP_RIGHT,
        BOTTOM_RIGHT_TO_TOP_LEFT,
        ;
    }
    data class GradientColors(
        val topLeft: Long,
        val topRight: Long,
        val bottomLeft: Long,
        val bottomRight: Long,
    )

    class ScreenWrapper {
        fun getWidth(): Int = ZRenderLib.getMinecraft().window.guiScaledWidth
        fun getHeight(): Int = ZRenderLib.getMinecraft().window.guiScaledHeight
        fun getFullWidth(): Int = ZRenderLib.getMinecraft().window.width
        fun getFullHeight(): Int = ZRenderLib.getMinecraft().window.height
        fun getScale(): Double = ZRenderLib.getMinecraft().window.guiScale.toDouble()
    }

    fun withMatrix(stack: PoseStack?, _partialTicks: Float = partialTicks, block: () -> Unit) {
        partialTicks = _partialTicks
        matrixPushCounter = 0

        batchDepth++
        try {
            if (stack != null) pushMatrix(UMatrixStack(stack))
            block()
        } finally {
            if (stack != null) popMatrix()
            if (--batchDepth == 0) flush()
        }

        if (matrixPushCounter > 0) {
            println("Warning: Render function missing a call to RenderUtils.popMatrix()")
        } else if (matrixPushCounter < 0) {
            println("Warning: Render function has too many calls to RenderUtils.popMatrix()")
        }
    }

    //#if MC>=26.3
    data class ActivePass(
        val pass: RenderPass,
        val encoder: CommandEncoder,
        val label: String,
        val colorTextureView: GpuTextureView,
        val depthTextureView: GpuTextureView?,
    )

    fun withRenderPass(
        label: String,
        colorTextureView: GpuTextureView,
        depthTextureView: GpuTextureView?,
        clearColor: Optional<Vector4fc> = Optional.empty(),
        clearDepth: OptionalDouble = OptionalDouble.empty(),
        block: (RenderPass) -> Unit,
    ) {
        activeRenderPass?.let {
            block(it)
            return
        }
        flush()

        val encoder = RenderSystem.getDevice().createCommandEncoder()
        //#if MC<26.4
        //$$val pass = encoder.createRenderPass({ label }, colorTextureView, clearColor, depthTextureView, clearDepth)
        //#else
        val pass = if (depthTextureView != null) {
            encoder.createRenderPass({ label }, RenderPassLayouts.COLOR_DEPTH, colorTextureView, clearColor, depthTextureView, clearDepth)
        } else {
            encoder.createRenderPass({ label }, RenderPassLayouts.COLOR_ONLY, colorTextureView, clearColor)
        }
        //#endif
        activeRenderPass = pass
        activePassState = ActivePass(pass, encoder, label, colorTextureView, depthTextureView)
        try {
            block(pass)
        } finally {
            activePassState?.pass?.close()
            activeRenderPass = null
            activePassState = null
        }
    }

    fun <T> suspendRenderPass(block: () -> T): T {
        val state = activePassState ?: return block()

        state.pass.close()
        activeRenderPass = null
        activePassState = null

        val result = block()

        val encoder = RenderSystem.getDevice().createCommandEncoder()
        //#if MC<26.4
        //$$val pass = encoder.createRenderPass(
        //$$    { state.label }, state.colorTextureView, Optional.empty(), state.depthTextureView, OptionalDouble.empty(),
        //$$)
        //#else
        val pass = if (state.depthTextureView != null) {
            encoder.createRenderPass(
                { state.label }, RenderPassLayouts.COLOR_DEPTH, state.colorTextureView, Optional.empty(), state.depthTextureView, OptionalDouble.empty(),
            )
        } else {
            encoder.createRenderPass(
                { state.label }, RenderPassLayouts.COLOR_ONLY, state.colorTextureView, Optional.empty(),
            )
        }
        //#endif
        activeRenderPass = pass
        activePassState = state.copy(pass = pass, encoder = encoder)

        return result
    }
    //#endif
}
