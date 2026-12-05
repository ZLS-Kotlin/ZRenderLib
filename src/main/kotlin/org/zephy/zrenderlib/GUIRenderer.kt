package org.zephy.zrenderlib

import org.zephy.zcore.LRUCacheMap
import net.minecraft.network.chat.Component
import net.minecraft.client.renderer.texture.DynamicTexture
import org.zephy.zrenderlib.renderstates.GUIRenderState
import org.zephy.zrenderlib.renderstates.GradientGUIRenderState
import org.zephy.zrenderlib.renderstates.TexturedGUIRenderState
import net.minecraft.client.gui.render.TextureSetup
import org.joml.Matrix3x2f
import net.minecraft.client.renderer.state.gui.GuiTextRenderState
import net.minecraft.client.gui.GuiGraphicsExtractor
import com.mojang.blaze3d.systems.RenderSystem

//#if MC<26.3
//$$import com.mojang.blaze3d.textures.AddressMode
//$$import com.mojang.blaze3d.textures.FilterMode
//#else
import com.mojang.renderpearl.api.textures.AddressMode
import com.mojang.renderpearl.api.textures.FilterMode
//#endif

import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.world.entity.Entity
import org.joml.Quaternionf
import org.joml.Vector2f
import org.joml.Vector3f

object GUIRenderer : BaseGUIRenderer() {
    override fun drawString(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        color: Long,
        textScale: Float,
        renderBackground: Boolean,
        textShadow: Boolean,
        maxWidth: Int,
        zOffset: Float
    ) {
        drawText(drawContext, Component.literal(text), xPosition, yPosition, color, textScale, renderBackground, textShadow, maxWidth, zOffset)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextWithShadowRGBA(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, red: Int = 255, green: Int = 255, blue: Int = 255, alpha: Int = 255, textScale: Float = 1f, renderBackground: Boolean = false, maxWidth: Int = 512, zOffset: Float = 0f) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RGBAColor(red, green, blue, alpha).getLong(), textScale, renderBackground, true, maxWidth, zOffset)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextWithShadow(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, color: Long = RenderUtils.colorized ?: RenderUtils.WHITE, textScale: Float = 1f, renderBackground: Boolean = false, maxWidth: Int = 512, zOffset: Float = 0f) {
        drawText(drawContext, text, xPosition, yPosition, color, textScale, renderBackground, true, maxWidth, zOffset)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextRGBA(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, red: Int = 255, green: Int = 255, blue: Int = 255, alpha: Int = 255, textScale: Float = 1f, renderBackground: Boolean = false, textShadow: Boolean = false, maxWidth: Int = 512, zOffset: Float = 0f) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RGBAColor(red, green, blue, alpha).getLong(), textScale, renderBackground, textShadow, maxWidth, zOffset)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextRGBAArray(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, colorArray: IntArray = intArrayOf(255, 255, 255, 255), textScale: Float = 1f, renderBackground: Boolean = false, textShadow: Boolean = false, maxWidth: Int = 512, zOffset: Float = 0f) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RGBAColor.fromIntArray(colorArray).getLongRGBA(), textScale, renderBackground, textShadow, maxWidth, zOffset)
    }

    @JvmStatic
    @JvmOverloads
    fun drawText(
        drawContext: GuiGraphicsExtractor,
        text: Component,
        xPosition: Float,
        yPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        textShadow: Boolean = false,
        maxWidth: Int = 512,
        zOffset: Float = 0f, // Useless in 1.21.6+, text is drawn on top of all elements
    ) {
        val (a, r, g, b) = RenderUtils.RGBAColor.fromLongRGBA(color).getIntComponentsARGB()
        if (a == 0) return
        val safeAlpha = if (a in 1..3) 4 else a
        val safeColorIntARGB = RenderUtils.ARGBColor(r, g, b, safeAlpha).getIntARGB()
        val backgroundColor = if (renderBackground) {
            RenderUtils.ARGBColor(0, 0, 0, 150)
        } else {
            RenderUtils.ARGBColor(0, 0, 0, 0)
        }
        val backgroundColorInt = backgroundColor.getIntARGB()

        val textRenderer = RenderUtils.getTextRenderer()
        var currentY = 0f
        val lines = RenderUtils.splitText(text, maxWidth).lines

        val backgroundColorLong = backgroundColor.getLongRGBA()
        lines.forEach { line ->
            val matrix = Matrix3x2f(drawContext.pose())
            matrix.translate(xPosition, yPosition + currentY)
            matrix.scale(textScale, textScale)

            if (renderBackground) {
                val textWidth = textRenderer.width(line)
                drawRect(
                    drawContext,
                    xPosition - (1f * textScale),
                    yPosition + currentY - (1f * textScale),
                    (textWidth + 1f) * textScale,
                    (textRenderer.lineHeight + 1f) * textScale,
                    backgroundColorLong,
                    0f,
                )
            }

            val textState = GuiTextRenderState(
                textRenderer,
                line.visualOrderText,
                matrix,
                0,
                0,
                safeColorIntARGB,
                backgroundColorInt,
                textShadow,
                true,
                drawContext.scissorStack.peek()
            )
            drawContext.guiRenderState.addText(textState)
            currentY += textRenderer.lineHeight * textScale
        }
    }

    override fun _drawLine(
        drawContext: GuiGraphicsExtractor,
        vertexList: List<Pair<Float, Float>>,
        color: Long,
        zOffset: Float,
    ) {
        val boundsList = vertexList.toList()
        drawContext.guiRenderState.addGuiElement(
            GUIRenderState(
                RenderUtils.matrixStack.to3x2Joml(),
                vertexList,
                boundsList,
                zOffset,
                RenderUtils.RGBAColor.fromLongRGBA(color),
                RenderPipelines.QUADS().build(),
                drawContext.scissorStack.peek(),
            )
        )
    }

    override fun _drawRect(
        drawContext: GuiGraphicsExtractor,
        vertexList: List<Pair<Float, Float>>,
        color: Long,
        zOffset: Float,
    ) {
        val boundsList = vertexList.toList()
        drawContext.guiRenderState.addGuiElement(
            GUIRenderState(
                RenderUtils.matrixStack.to3x2Joml(),
                vertexList,
                boundsList,
                zOffset,
                RenderUtils.RGBAColor.fromLongRGBA(color),
                RenderPipelines.QUADS().build(),
                drawContext.scissorStack.peek(),
            )
        )
    }

    override fun _drawRoundedRect(
        drawContext: GuiGraphicsExtractor,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        vertexList: List<Pair<Float, Float>>,
        color: Long,
        zOffset: Float,
    ) {
        val boundsList = listOf(
            Pair(x1, y1),
            Pair(x2, y1),
            Pair(x2, y2),
            Pair(x1, y2)
        )

        drawContext.guiRenderState.addGuiElement(
            GUIRenderState(
                RenderUtils.matrixStack.to3x2Joml(),
                vertexList,
                boundsList,
                zOffset,
                RenderUtils.RGBAColor.fromLongRGBA(color),
                RenderPipelines.QUADS().build(),
                drawContext.scissorStack.peek(),
            )
        )
    }

    override fun _drawGradient(
        drawContext: GuiGraphicsExtractor,
        vertexAndColorList: List<Triple<Float, Float, Long>>,
        zOffset: Float,
    ) {
        val boundsList = vertexAndColorList.map { (x, y, _) -> Pair(x, y) }
        drawContext.guiRenderState.addGuiElement(
            GradientGUIRenderState(
                GUIRenderState(
                    RenderUtils.matrixStack.to3x2Joml(),
                    listOf(),
                    boundsList,
                    zOffset,
                    RenderUtils.RGBAColor(255, 255, 255, 255),
                    RenderPipelines.QUADS().build(),
                    drawContext.scissorStack.peek(),
                ),
                vertexAndColorList,
            )
        )
    }

    override fun _drawCircle(
        drawContext: GuiGraphicsExtractor,
        minX: Float,
        maxX: Float,
        minY: Float,
        maxY: Float,
        vertexList: List<Pair<Float, Float>>,
        color: Long,
        zOffset: Float,
    ) {
        val boundsList = listOf(
            Pair(minX, minY),
            Pair(maxX, minY),
            Pair(maxX, maxY),
            Pair(minX, maxY)
        )

        drawContext.guiRenderState.addGuiElement(
            GUIRenderState(
                RenderUtils.matrixStack.to3x2Joml(),
                vertexList,
                boundsList,
                zOffset,
                RenderUtils.RGBAColor.fromLongRGBA(color),
                RenderPipelines.QUADS().build(),
                drawContext.scissorStack.peek(),
            )
        )
    }

    override fun _drawImage(
        drawContext: GuiGraphicsExtractor,
        image: Image,
        texture: DynamicTexture,
        vertexList: List<Pair<Float, Float>>,
        uvList: List<Pair<Float, Float>>,
        color: Long,
        zOffset: Float,
    ) {
        val sampler = RenderSystem.getSamplerCache().getSampler(
            AddressMode.CLAMP_TO_EDGE,
            AddressMode.CLAMP_TO_EDGE,
            FilterMode.LINEAR,
            FilterMode.NEAREST,
            false
        )
        val boundsList = vertexList.toList()
        drawContext.guiRenderState.addGuiElement(
            TexturedGUIRenderState(
                GUIRenderState(
                    RenderUtils.matrixStack.to3x2Joml(),
                    vertexList,
                    boundsList,
                    zOffset,
                    RenderUtils.RGBAColor.fromLongRGBA(color),
                    RenderPipelines.TEXTURED_QUADS().build(),
                    drawContext.scissorStack.peek()
                ),
                TextureSetup.singleTexture(texture.textureView, sampler),
                uvList,
            )
        )
    }

    val cachedEntityRenderStateResultsMap: LRUCacheMap<String, EntityRenderStateResult> = LRUCacheMap(64)
    data class EntityRenderStateResult(
        val rotation: Quaternionf,
        val xRotation: Quaternionf,
        val scale: Float,
        val translation: Vector3f,
        val bodyRot: Float,
        val yRot: Float,
        val xRot: Float,
        val boundingBoxWidth: Float,
        val boundingBoxHeight: Float,
    )

    fun <T : Entity, R : EntityRenderState> getBaseEntityRenderState(entity: Entity): R {
        val mc = ZRenderLib.getMinecraft()
        val partialTicks = mc.deltaTracker.getGameTimeDeltaPartialTick(true)
        @Suppress("UNCHECKED_CAST")
        val entityRenderer = mc.entityRenderDispatcher.getRenderer(entity) as EntityRenderer<T, R>
        val renderState = entityRenderer.createRenderState()
        @Suppress("UNCHECKED_CAST")
        entityRenderer.extractRenderState(entity as T, renderState, partialTicks)
        return renderState
    }

    fun applyEntityRenderStateResult(
        renderState: LivingEntityRenderState,
        entityRenderStateResult: EntityRenderStateResult,
    ) {
        renderState.bodyRot = entityRenderStateResult.bodyRot
        renderState.yRot = entityRenderStateResult.yRot
        renderState.xRot = entityRenderStateResult.xRot
        renderState.boundingBoxWidth = entityRenderStateResult.boundingBoxWidth
        renderState.boundingBoxHeight = entityRenderStateResult.boundingBoxHeight
    }

    fun getEntityRenderStateResult(
        renderState: LivingEntityRenderState,
        scale: Float,
        yawDegrees: Float = -30f,
        pitchDegrees: Float = 5f,
        cacheTag: String? = null,
    ) : EntityRenderStateResult {
        cacheTag?.let {
            if (cachedEntityRenderStateResultsMap.has(cacheTag)) {
                val cacheValue = cachedEntityRenderStateResultsMap.get(it)!!
                applyEntityRenderStateResult(renderState, cacheValue)
                return cacheValue
            }
        }

        val xAngle = Math.toRadians(yawDegrees.toDouble()).toFloat()
        val yAngle = Math.toRadians(pitchDegrees.toDouble()).toFloat()

        val rotation = Quaternionf().rotateZ(Math.PI.toFloat())
        val xRotation = Quaternionf().rotateX(yAngle)
        rotation.mul(xRotation)

        val bodyRot = 180.0f + xAngle * 20.0f
        val yRot = xAngle * 20.0f
        val xRot = -yAngle * 20.0f
        val boundingBoxWidth = renderState.boundingBoxWidth / renderState.scale
        val boundingBoxHeight = renderState.boundingBoxHeight / renderState.scale
        val translation = Vector3f(0f, renderState.boundingBoxHeight / 2f, 0f)
        val entityRenderStateResult = EntityRenderStateResult(
            rotation,
            xRotation,
            scale,
            translation,
            bodyRot,
            yRot,
            xRot,
            boundingBoxWidth,
            boundingBoxHeight,
        )
        applyEntityRenderStateResult(renderState, entityRenderStateResult)
        cacheTag?.let {
            cachedEntityRenderStateResultsMap.put(it, entityRenderStateResult)
        }
        return entityRenderStateResult
    }

    fun <R : EntityRenderState> drawEntity(
        drawContext: GuiGraphicsExtractor,
        renderState: R,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        entityRenderStateResult: EntityRenderStateResult,
    ) {
        drawEntity(
            drawContext,
            renderState,
            x,
            y,
            width,
            height,
            entityRenderStateResult.scale,
            entityRenderStateResult.translation,
            entityRenderStateResult.rotation,
            entityRenderStateResult.xRotation,
        )
    }

    fun <R : EntityRenderState> drawEntity(
        drawContext: GuiGraphicsExtractor,
        renderState: R,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        scale: Float,
        translation: Vector3f,
        rotation: Quaternionf,
        xRotation: Quaternionf,
    ) {
        val pose = drawContext.pose()
        val topLeft = pose.transformPosition(x, y, Vector2f())
        val bottomRight = pose.transformPosition(x + width, y + height, Vector2f())

        drawContext.entity(
            renderState,
            scale / RenderUtils.screen.getScale().toFloat(),
            translation,
            rotation,
            xRotation,
            topLeft.x.toInt(),
            topLeft.y.toInt(),
            bottomRight.x.toInt(),
            bottomRight.y.toInt(),
        )
    }
}
