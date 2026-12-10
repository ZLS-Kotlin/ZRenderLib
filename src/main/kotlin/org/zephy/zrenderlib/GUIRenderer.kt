package org.zephy.zrenderlib

import org.zephy.zcore.LRUCacheMap
import net.minecraft.network.chat.Component
import net.minecraft.client.renderer.state.gui.GuiTextRenderState
import net.minecraft.client.gui.GuiGraphicsExtractor

import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.world.entity.Entity
import org.joml.Matrix3x2f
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
    ) {
        drawTextLines(drawContext, RenderUtils.splitString(text, maxWidth), xPosition, yPosition, color, textScale, renderBackground, textShadow)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextWithShadowRGBA(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, red: Int = 255, green: Int = 255, blue: Int = 255, alpha: Int = 255, textScale: Float = 1f, renderBackground: Boolean = false, maxWidth: Int = 512) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RenderColor(red, green, blue, alpha).getLong(), textScale, renderBackground, true, maxWidth)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextWithShadow(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, color: Long = RenderUtils.colorized ?: RenderUtils.WHITE, textScale: Float = 1f, renderBackground: Boolean = false, maxWidth: Int = 512) {
        drawText(drawContext, text, xPosition, yPosition, color, textScale, renderBackground, true, maxWidth)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextRGBA(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, red: Int = 255, green: Int = 255, blue: Int = 255, alpha: Int = 255, textScale: Float = 1f, renderBackground: Boolean = false, textShadow: Boolean = false, maxWidth: Int = 512) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RenderColor(red, green, blue, alpha).getLong(), textScale, renderBackground, textShadow, maxWidth)
    }

    @JvmStatic
    @JvmOverloads
    fun drawTextRGBAArray(
        drawContext: GuiGraphicsExtractor,
        text: Component, xPosition: Float, yPosition: Float, colorArray: IntArray = intArrayOf(255, 255, 255, 255), textScale: Float = 1f, renderBackground: Boolean = false, textShadow: Boolean = false, maxWidth: Int = 512) {
        drawText(drawContext, text, xPosition, yPosition, RenderUtils.RenderColor.fromIntArray(colorArray).getLongRGBA(), textScale, renderBackground, textShadow, maxWidth)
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
    ) {
        drawTextLines(drawContext, RenderUtils.splitText(text, maxWidth), xPosition, yPosition, color, textScale, renderBackground, textShadow)
    }

    private fun drawTextLines(
        drawContext: GuiGraphicsExtractor,
        textLines: RenderUtils.TextLines,
        xPosition: Float,
        yPosition: Float,
        color: Long,
        textScale: Float,
        renderBackground: Boolean,
        textShadow: Boolean,
    ) {
        val alpha = (color and 0xFF).toInt()
        if (alpha == 0) return
        val lines = textLines.lines
        if (lines.isEmpty()) return

        val textRenderer = RenderUtils.getTextRenderer()
        val lineHeight = textRenderer.lineHeight
        val lineStep = lineHeight * textScale
        val scissor = drawContext.scissorStack.peek()
        val baseMatrix = RenderUtils.guiMatrix(drawContext)
        val pad = if (renderBackground) textScale else 0f
        val extraPad = (if (textShadow || renderBackground) textScale else 0f) + textScale
        if (scissor != null && isClippedByScissor(
                baseMatrix,
                scissor,
                xPosition - pad,
                yPosition - pad,
                xPosition + textLines.width * textScale + extraPad,
                yPosition + lines.size * lineStep + extraPad,
            )
        ) return

        val colorARGB = RenderUtils.rgbaToArgb(if (alpha < 4) (color and 0xFFFFFF00L) or 4L else color)
        val lineWidths = textLines.lineWidths
        var currentY = 0f
        for (i in lines.indices) {
            val line = lines[i]
            val lineWidth = if (i < lineWidths.size) lineWidths[i] else RenderUtils.getStringWidth(line)
            if (scissor != null && isClippedByScissor(
                    baseMatrix,
                    scissor,
                    xPosition - pad,
                    yPosition + currentY - pad,
                    xPosition + lineWidth * textScale + extraPad,
                    yPosition + currentY + lineStep + extraPad,
                )
            ) {
                currentY += lineStep
                continue
            }
            if (renderBackground) {
                drawRect(
                    drawContext,
                    xPosition - textScale,
                    yPosition + currentY - textScale,
                    (lineWidth + 1f) * textScale,
                    (lineHeight + 1f) * textScale,
                    0x00000096L,
                )
            }
            val matrix = Matrix3x2f(baseMatrix)
            matrix.translate(xPosition, yPosition + currentY)
            matrix.scale(textScale, textScale)

            drawContext.guiRenderState.addText(
                GuiTextRenderState(
                    textRenderer,
                    line.visualOrderText,
                    matrix,
                    0,
                    0,
                    colorARGB,
                    0,
                    textShadow,
                    true,
                    scissor,
                )
            )
            currentY += lineStep
        }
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
