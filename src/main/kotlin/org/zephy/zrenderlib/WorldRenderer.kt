package org.zephy.zrenderlib

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.font.TextRenderable
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.Component
import org.joml.Matrix4f

object WorldRenderer : BaseWorldRenderer() {
    override fun drawString(text: String, xPosition: Float, yPosition: Float, zPosition: Float, color: Long, scale: Float, renderBackground: Boolean, centered: Boolean, textShadow: Boolean, disableDepth: Boolean, maxWidth: Int) {
        drawTextLines(RenderUtils.splitString(text, maxWidth), xPosition, yPosition, zPosition, color, scale, renderBackground, centered, textShadow, disableDepth)
    }

    @JvmStatic
    fun getLineRenderLayer(disableDepth: Boolean) = RenderLayers.lines(disableDepth)

    @JvmStatic
    fun getQuadRenderLayer(disableDepth: Boolean) = RenderLayers.quads(disableDepth)

    @JvmStatic
    fun getTriangleStripRenderLayer(disableDepth: Boolean) = RenderLayers.triangleStrip(disableDepth)

    @JvmStatic
    fun getTriangleRenderLayer(disableDepth: Boolean) = RenderLayers.triangles(disableDepth)

    @JvmStatic
    @JvmOverloads
    fun drawTextRGBA(text: Component, xPosition: Float, yPosition: Float, zPosition: Float, red: Int = 255, green: Int = 255, blue: Int = 255, alpha: Int = 255, scale: Float = 1f, renderBackground: Boolean = false, centered: Boolean = false, textShadow: Boolean = true, disableDepth: Boolean = false, maxWidth: Int = 512) {
        drawText(text, xPosition, yPosition, zPosition, RenderUtils.RenderColor(red, green, blue, alpha).getLong(), scale, renderBackground, centered, textShadow, disableDepth, maxWidth)
    }

    private val textMatrix = Matrix4f()
    private var textDisplayMode = Font.DisplayMode.NORMAL
    private var lastTextRenderType: RenderType? = null
    private var lastTextConsumer: VertexConsumer? = null
    private val textVisitor = object : Font.GlyphVisitor {
        override fun acceptRenderable(renderable: TextRenderable) {
            val renderType = renderable.renderType(textDisplayMode)
            val consumer = if (renderType === lastTextRenderType) {
                lastTextConsumer!!
            } else {
                lastTextRenderType = renderType
                RenderUtils.vertexConsumer(renderType, merge = true).also { lastTextConsumer = it }
            }
            renderable.render(textMatrix, consumer, 15728880, false)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun drawText(
        text: Component,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        scale: Float = 1f,
        renderBackground: Boolean = false,
        centered: Boolean = false,
        textShadow: Boolean = true,
        disableDepth: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawTextLines(RenderUtils.splitText(text, maxWidth), xPosition, yPosition, zPosition, color, scale, renderBackground, centered, textShadow, disableDepth)
    }

    private fun drawTextLines(
        textLines: RenderUtils.TextLines,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: Long,
        scale: Float,
        renderBackground: Boolean,
        centered: Boolean,
        textShadow: Boolean,
        disableDepth: Boolean,
    ) {
        val lines = textLines.lines
        val lineWidths = textLines.lineWidths
        val fontRenderer = RenderUtils.getTextRenderer()
        val camera = RenderUtils.getCamera()
        val cameraPos = RenderUtils.getCameraPos(camera)
        val rotation = camera.rotation()

        val adjustedScale = scale * 0.05f
        val xShift = -textLines.width / 2f
        val yShift = -textLines.height / 2f
        var yOffset = 0
        val backgroundColorInt = if (renderBackground) 0x96000000.toInt() else 0
        val colorInt = RenderUtils.rgbaToArgb(color)
        val baseModel = RenderUtils.matrixStack.peek().model
        val relX = (xPosition - cameraPos.x).toFloat()
        val relY = (yPosition - cameraPos.y).toFloat()
        val relZ = (zPosition - cameraPos.z).toFloat()
        val lineStep = fontRenderer.lineHeight + 1

        textDisplayMode = if (disableDepth || RenderUtils.isDepthDisabled()) Font.DisplayMode.SEE_THROUGH else Font.DisplayMode.NORMAL
        try {
            for (i in lines.indices) {
                val line = lines[i]
                textMatrix.set(baseModel)
                    .translate(relX, relY + yOffset * adjustedScale, relZ)
                    .rotate(rotation)
                    .scale(adjustedScale, -adjustedScale, adjustedScale)

                val centerShift = if (centered) {
                    val lineWidth = if (i < lineWidths.size) lineWidths[i] else RenderUtils.getStringWidth(line)
                    xShift + (lineWidth / 2f)
                } else 0f

                fontRenderer.prepareText(
                    line.visualOrderText,
                    xShift - centerShift,
                    yShift + yOffset,
                    colorInt,
                    textShadow,
                    false,
                    backgroundColorInt,
                ).visit(textVisitor)

                yOffset += lineStep
            }
        } finally {
            lastTextRenderType = null
            lastTextConsumer = null
        }
        RenderUtils.colorized = RenderUtils.WHITE
        RenderUtils.submit()
    }
}
