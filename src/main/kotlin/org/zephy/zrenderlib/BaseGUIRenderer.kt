package org.zephy.zrenderlib

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import org.joml.Matrix3x2f
import org.zephy.zrenderlib.RenderUtils.RenderColor
import org.zephy.zrenderlib.renderstates.GUIRenderState
import org.zephy.zrenderlib.renderstates.GradientGUIRenderState
import org.zephy.zrenderlib.renderstates.TexturedGUIRenderState

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import com.mojang.blaze3d.systems.RenderSystem

//#if MC<26.3
//$$import com.mojang.blaze3d.textures.AddressMode
//$$import com.mojang.blaze3d.textures.FilterMode
//#else
import com.mojang.renderpearl.api.textures.AddressMode
import com.mojang.renderpearl.api.textures.FilterMode
//#endif

//#if MC>=26.4
import net.minecraft.client.gui.GuiPipeline
//#endif

abstract class BaseGUIRenderer {
    //#if MC<26.4
    //$$private val colorPipeline by lazy(LazyThreadSafetyMode.NONE) {
    //$$    RenderPipelines.QUADS().setLocation("gui_quads").setDepthTestFunction(null).build()
    //$$}
    //$$private val texturedPipeline by lazy(LazyThreadSafetyMode.NONE) {
    //$$    RenderPipelines.TEXTURED_QUADS().setLocation("gui_textured_quads").setDepthTestFunction(null).build()
    //$$}
    //#else
    private val colorPipeline: GuiPipeline by lazy(LazyThreadSafetyMode.NONE) {
        GuiPipeline.of { RenderPipelines.QUADS().setLocation("gui_quads").setDepthTestFunction(null).build() }
    }
    private val texturedPipeline: GuiPipeline by lazy(LazyThreadSafetyMode.NONE) {
        GuiPipeline.of { RenderPipelines.TEXTURED_QUADS().setLocation("gui_textured_quads").setDepthTestFunction(null).build() }
    }
    //#endif
    private val imageSampler by lazy(LazyThreadSafetyMode.NONE) {
        RenderSystem.getSamplerCache().getSampler(
            AddressMode.CLAMP_TO_EDGE,
            AddressMode.CLAMP_TO_EDGE,
            FilterMode.LINEAR,
            FilterMode.NEAREST,
            false,
        )
    }

    private var edgeScratch = FloatArray(256)
    private val quarterTrigCache = HashMap<Int, FloatArray>()
    private val circleTrigCache = HashMap<Int, FloatArray>()

    private fun ensureEdgeScratch(floatCount: Int): FloatArray {
        if (edgeScratch.size < floatCount) edgeScratch = FloatArray(floatCount)
        return edgeScratch
    }

    private fun quarterTrig(segments: Int): FloatArray = quarterTrigCache.getOrPut(segments) {
        val table = FloatArray((segments + 1) * 2)
        val step = (PI / 2.0) / segments
        for (i in 0..segments) {
            val a = step * i
            table[i * 2] = cos(a).toFloat()
            table[i * 2 + 1] = sin(a).toFloat()
        }
        table
    }

    private fun circleTrig(edges: Int): FloatArray = circleTrigCache.getOrPut(edges) {
        val table = FloatArray((edges + 1) * 2)
        val step = (2.0 * PI) / edges
        for (i in 0..edges) {
            val a = (i % edges) * step
            table[i * 2] = cos(a).toFloat()
            table[i * 2 + 1] = sin(a).toFloat()
        }
        table
    }

    protected fun isClippedByScissor(
        matrix: Matrix3x2f,
        scissor: ScreenRectangle?,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
    ): Boolean {
        if (scissor == null) return false
        val sLeft = scissor.left()
        val sRight = scissor.right()
        val sTop = scissor.top()
        val sBottom = scissor.bottom()
        if (sRight <= sLeft || sBottom <= sTop) return true

        val m00 = matrix.m00()
        val m01 = matrix.m01()
        val m10 = matrix.m10()
        val m11 = matrix.m11()
        val m20 = matrix.m20()
        val m21 = matrix.m21()

        if (m01 == 0f && m10 == 0f) {
            val tx1 = m00 * x1 + m20
            val tx2 = m00 * x2 + m20
            if (maxOf(tx1, tx2) <= sLeft || minOf(tx1, tx2) >= sRight) return true
            val ty1 = m11 * y1 + m21
            val ty2 = m11 * y2 + m21
            return maxOf(ty1, ty2) <= sTop || minOf(ty1, ty2) >= sBottom
        }

        val cx0 = m00 * x1 + m10 * y1 + m20
        val cy0 = m01 * x1 + m11 * y1 + m21
        val cx1 = m00 * x2 + m10 * y1 + m20
        val cy1 = m01 * x2 + m11 * y1 + m21
        val cx2 = m00 * x2 + m10 * y2 + m20
        val cy2 = m01 * x2 + m11 * y2 + m21
        val cx3 = m00 * x1 + m10 * y2 + m20
        val cy3 = m01 * x1 + m11 * y2 + m21

        val minX = minOf(minOf(cx0, cx1), minOf(cx2, cx3))
        val maxX = maxOf(maxOf(cx0, cx1), maxOf(cx2, cx3))
        if (maxX <= sLeft || minX >= sRight) return true
        val minY = minOf(minOf(cy0, cy1), minOf(cy2, cy3))
        val maxY = maxOf(maxOf(cy0, cy1), maxOf(cy2, cy3))
        return maxY <= sTop || minY >= sBottom
    }

    private fun addShape(
        drawContext: GuiGraphicsExtractor,
        matrix: Matrix3x2f,
        scissor: ScreenRectangle?,
        vertices: FloatArray,
        color: Long,
    ) {
        if ((color and 0xFFL) == 0L) return
        drawContext.guiRenderState.addGuiElement(
            GUIRenderState(
                matrix,
                vertices,
                RenderUtils.rgbaToArgb(color),
                colorPipeline,
                scissor,
            )
        )
    }

    private fun addShape(drawContext: GuiGraphicsExtractor, vertices: FloatArray, color: Long) {
        addShape(drawContext, RenderUtils.guiMatrix(drawContext), drawContext.scissorStack.peek(), vertices, color)
    }

    private fun fan(centerX: Float, centerY: Float, edges: FloatArray, count: Int): FloatArray {
        val triangles = count - 1
        val vertices = FloatArray(((triangles + 1) / 2) * 8)
        var v = 0
        var i = 0
        while (i < triangles) {
            val last = if (i + 1 < triangles) i + 2 else i + 1
            vertices[v++] = centerX
            vertices[v++] = centerY
            vertices[v++] = edges[i * 2]
            vertices[v++] = edges[i * 2 + 1]
            vertices[v++] = edges[(i + 1) * 2]
            vertices[v++] = edges[(i + 1) * 2 + 1]
            vertices[v++] = edges[last * 2]
            vertices[v++] = edges[last * 2 + 1]
            i += 2
        }
        return vertices
    }

    @JvmOverloads
    fun drawStringWithShadowRGBA(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, RenderColor(red, green, blue, alpha).getLong(), textScale, renderBackground, true, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringWithShadowRGBAArray(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, RenderColor.fromIntArray(colorArray).getLongRGBA(), textScale, renderBackground, true, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringWithShadowRenderColor(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, color.getLongRGBA(), textScale, renderBackground, true, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringWithShadow(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, color, textScale, renderBackground, true, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringRGBA(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        textShadow: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, RenderColor(red, green, blue, alpha).getLong(), textScale, renderBackground, textShadow, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringRGBAArray(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        textShadow: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, RenderColor.fromIntArray(colorArray).getLongRGBA(), textScale, renderBackground, textShadow, maxWidth
        )
    }

    @JvmOverloads
    fun drawStringRenderColor(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        textShadow: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(
            drawContext,
            text, xPosition, yPosition, color.getLongRGBA(), textScale, renderBackground, textShadow, maxWidth
        )
    }

    abstract fun drawString(
        drawContext: GuiGraphicsExtractor,
        text: String,
        xPosition: Float,
        yPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        textScale: Float = 1f,
        renderBackground: Boolean = false,
        textShadow: Boolean = false,
        maxWidth: Int = 512,
    )

    @JvmOverloads
    fun drawLineRGBA(
        drawContext: GuiGraphicsExtractor,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        lineThickness: Float = 1f,
    ) {
        drawLine(
            drawContext,
            startX, startY, endX, endY, RenderColor(red, green, blue, alpha).getLong(), lineThickness
        )
    }

    @JvmOverloads
    fun drawLineRGBAArray(
        drawContext: GuiGraphicsExtractor,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        lineThickness: Float = 1f,
    ) {
        drawLine(
            drawContext,
            startX, startY, endX, endY, RenderColor.fromIntArray(colorArray).getLongRGBA(), lineThickness
        )
    }

    @JvmOverloads
    fun drawLineRenderColor(
        drawContext: GuiGraphicsExtractor,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        lineThickness: Float = 1f,
    ) {
        drawLine(
            drawContext,
            startX, startY, endX, endY, color.getLongRGBA(), lineThickness
        )
    }

    @JvmOverloads
    fun drawLine(
        drawContext: GuiGraphicsExtractor,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        lineThickness: Float = 1f,
    ) {
        if ((color and 0xFFL) == 0L) return
        val halfThickness = lineThickness / 2f
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && isClippedByScissor(
                matrix, scissor,
                minOf(startX, endX) - halfThickness, minOf(startY, endY) - halfThickness,
                maxOf(startX, endX) + halfThickness, maxOf(startY, endY) + halfThickness,
            )
        ) return

        val dx = endX - startX
        val dy = endY - startY
        val len = sqrt(dx * dx + dy * dy)
        val offsetX = if (len > 0) -dy / len * halfThickness else 0f
        val offsetY = if (len > 0) dx / len * halfThickness else 0f

        addShape(
            drawContext,
            matrix,
            scissor,
            floatArrayOf(
                startX + offsetX, startY + offsetY,
                endX + offsetX, endY + offsetY,
                endX - offsetX, endY - offsetY,
                startX - offsetX, startY - offsetY,
            ),
            color,
        )
    }

    @JvmOverloads
    fun drawSquareRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        size: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, size, size, RenderColor(red, green, blue, alpha).getLong()
        )
    }

    @JvmOverloads
    fun drawSquareRGBAArray(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        size: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, size, size, RenderColor.fromIntArray(colorArray).getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawSquareRenderColor(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        size: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, size, size, color.getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawSquare(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        size: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, size, size, color
        )
    }

    @JvmOverloads
    fun drawRectRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, width, height, RenderColor(red, green, blue, alpha).getLong()
        )
    }

    @JvmOverloads
    fun drawRectRGBAArray(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, width, height, RenderColor.fromIntArray(colorArray).getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawRectRenderColor(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
    ) {
        drawRect(
            drawContext,
            xPosition, yPosition, width, height, color.getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawRect(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
    ) {
        if ((color and 0xFFL) == 0L) return
        val x2 = xPosition + width
        val y2 = yPosition + height
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && isClippedByScissor(matrix, scissor, xPosition, yPosition, x2, y2)) return
        addShape(drawContext, matrix, scissor, floatArrayOf(xPosition, yPosition, xPosition, y2, x2, y2, x2, yPosition), color)
    }

    @JvmOverloads
    fun drawRoundedRectRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float,
        height: Float,
        radius: Float = 4f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        flatCorners: Int = RenderUtils.FLAT_NONE,
        segments: Int = 0,
    ) {
        drawRoundedRect(
            drawContext,
            xPosition, yPosition, width, height, radius, RenderColor(red, green, blue, alpha).getLong(), flatCorners, segments
        )
    }

    @JvmOverloads
    fun drawRoundedRectRGBAArray(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float,
        height: Float,
        radius: Float = 4f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        flatCorners: Int = RenderUtils.FLAT_NONE,
        segments: Int = 0,
    ) {
        drawRoundedRect(
            drawContext,
            xPosition, yPosition, width, height, radius, RenderColor.fromIntArray(colorArray).getLongRGBA(), flatCorners, segments
        )
    }

    @JvmOverloads
    fun drawRoundedRectRenderColor(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        radius: Float = 4f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        flatCorners: Int = RenderUtils.FLAT_NONE,
        segments: Int = 0,
    ) {
        drawRoundedRect(
            drawContext,
            xPosition, yPosition, width, height, radius, color.getLongRGBA(), flatCorners, segments
        )
    }

    @JvmOverloads
    fun drawRoundedRect(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        radius: Float = 4f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        flatCorners: Int = RenderUtils.FLAT_NONE,
        segments: Int = 0,
    ) {
        if ((color and 0xFFL) == 0L) return
        val x1 = xPosition
        val y1 = yPosition
        val x2 = xPosition + width
        val y2 = yPosition + height
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && isClippedByScissor(matrix, scissor, x1, y1, x2, y2)) return

        val centerX = (x1 + x2) / 2f
        val centerY = (y1 + y2) / 2f
        val r = radius.coerceAtMost(minOf(width, height) / 2f)

        val segmentCount = if (segments > 0) segments else (r * RenderUtils.screen.getScale().toFloat() / 2f).toInt().coerceIn(2, 16)
        val edges = ensureEdgeScratch((5 + 4 * (segmentCount + 1)) * 2)
        val trig = if (r > 0f && flatCorners != RenderUtils.ALL_FLAT_CORNERS) quarterTrig(segmentCount) else null
        var count = 0

        edges[0] = x2 - r
        edges[1] = y1
        count++

        // Top-Right (270..360): cos(270+a)=sin(a), sin(270+a)=-cos(a)
        if ((flatCorners and RenderUtils.FLAT_TOP_RIGHT) != 0 || r <= 0f) {
            edges[count * 2] = x2
            edges[count * 2 + 1] = y1
            count++
        } else {
            val cx = x2 - r
            val cy = y1 + r
            val t = trig!!
            for (i in 1..segmentCount) {
                edges[count * 2] = cx + r * t[i * 2 + 1]
                edges[count * 2 + 1] = cy - r * t[i * 2]
                count++
            }
            edges[count * 2] = x2
            edges[count * 2 + 1] = y1 + r
            count++
        }

        edges[count * 2] = x2
        edges[count * 2 + 1] = y2 - r
        count++

        // Bottom-Right (0..90): cos(a), sin(a)
        if ((flatCorners and RenderUtils.FLAT_BOTTOM_RIGHT) != 0 || r <= 0f) {
            edges[count * 2] = x2
            edges[count * 2 + 1] = y2
            count++
        } else {
            val cx = x2 - r
            val cy = y2 - r
            val t = trig!!
            for (i in 1..segmentCount) {
                edges[count * 2] = cx + r * t[i * 2]
                edges[count * 2 + 1] = cy + r * t[i * 2 + 1]
                count++
            }
            edges[count * 2] = x2 - r
            edges[count * 2 + 1] = y2
            count++
        }

        edges[count * 2] = x1 + r
        edges[count * 2 + 1] = y2
        count++

        // Bottom-Left (90..180): cos(90+a)=-sin(a), sin(90+a)=cos(a)
        if ((flatCorners and RenderUtils.FLAT_BOTTOM_LEFT) != 0 || r <= 0f) {
            edges[count * 2] = x1
            edges[count * 2 + 1] = y2
            count++
        } else {
            val cx = x1 + r
            val cy = y2 - r
            val t = trig!!
            for (i in 1..segmentCount) {
                edges[count * 2] = cx - r * t[i * 2 + 1]
                edges[count * 2 + 1] = cy + r * t[i * 2]
                count++
            }
            edges[count * 2] = x1
            edges[count * 2 + 1] = y2 - r
            count++
        }

        edges[count * 2] = x1
        edges[count * 2 + 1] = y1 + r
        count++

        // Top-Left (180..270): cos(180+a)=-cos(a), sin(180+a)=-sin(a)
        if ((flatCorners and RenderUtils.FLAT_TOP_LEFT) != 0 || r <= 0f) {
            edges[count * 2] = x1
            edges[count * 2 + 1] = y1
            count++
        } else {
            val cx = x1 + r
            val cy = y1 + r
            val t = trig!!
            for (i in 1..segmentCount) {
                edges[count * 2] = cx - r * t[i * 2]
                edges[count * 2 + 1] = cy - r * t[i * 2 + 1]
                count++
            }
            edges[count * 2] = x1 + r
            edges[count * 2 + 1] = y1
            count++
        }

        edges[count * 2] = x2 - r
        edges[count * 2 + 1] = y1
        count++

        addShape(drawContext, matrix, scissor, fan(centerX, centerY, edges, count), color)
    }

    @JvmOverloads
    fun drawSimpleGradientRGBA(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        startRed: Int = 255,
        startGreen: Int = 255,
        startBlue: Int = 255,
        startAlpha: Int = 255,
        endRed: Int = 0,
        endGreen: Int = 0,
        endBlue: Int = 0,
        endAlpha: Int = 255,
        direction: RenderUtils.GradientDirection = RenderUtils.GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT,
    ) {
        val startColor = RenderColor(startRed, startGreen, startBlue, startAlpha).getLong()
        val endColor = RenderColor(endRed, endGreen, endBlue, endAlpha).getLong()
        drawSimpleGradient(
            drawContext,
            x, y, width, height, startColor, endColor, direction
        )
    }

    @JvmOverloads
    fun drawSimpleGradientRGBAArray(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        startColorArray: IntArray = intArrayOf(255, 255, 255, 255),
        endColorArray: IntArray = intArrayOf(255, 255, 255, 255),
        direction: RenderUtils.GradientDirection = RenderUtils.GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT,
    ) {
        val startColor = RenderColor.fromIntArray(startColorArray).getLong()
        val endColor = RenderColor.fromIntArray(endColorArray).getLong()
        drawSimpleGradient(
            drawContext,
            x, y, width, height, startColor, endColor, direction
        )
    }

    @JvmOverloads
    fun drawSimpleGradient(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        startColor: Long = RenderUtils.WHITE,
        endColor: Long = RenderUtils.BLACK,
        direction: RenderUtils.GradientDirection = RenderUtils.GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT,
    ) {
        val gradientColors = RenderUtils.getGradientColors(direction, startColor, endColor)
        drawGradient(
            drawContext,
            x, y, width, height, gradientColors.topLeft, gradientColors.topRight, gradientColors.bottomLeft, gradientColors.bottomRight, direction
        )
    }

    @JvmOverloads
    fun drawGradient(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        topLeftColor: Long = RenderUtils.WHITE,
        topRightColor: Long = RenderUtils.WHITE,
        bottomLeftColor: Long = RenderUtils.BLACK,
        bottomRightColor: Long = RenderUtils.BLACK,
        direction: RenderUtils.GradientDirection = RenderUtils.GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT,
    ) {
        val x2 = x + width
        val y2 = y + height
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && isClippedByScissor(matrix, scissor, x, y, x2, y2)) return
        val topLeft = RenderUtils.rgbaToArgb(topLeftColor)
        val topRight = RenderUtils.rgbaToArgb(topRightColor)
        val bottomLeft = RenderUtils.rgbaToArgb(bottomLeftColor)
        val bottomRight = RenderUtils.rgbaToArgb(bottomRightColor)

        val [vertices, colors] = when (direction) {
            RenderUtils.GradientDirection.TOP_TO_BOTTOM,
            RenderUtils.GradientDirection.RIGHT_TO_LEFT,
            RenderUtils.GradientDirection.TOP_RIGHT_TO_BOTTOM_LEFT ->
                floatArrayOf(x, y, x, y2, x2, y2, x2, y) to intArrayOf(topLeft, bottomLeft, bottomRight, topRight)

            RenderUtils.GradientDirection.BOTTOM_TO_TOP,
            RenderUtils.GradientDirection.BOTTOM_RIGHT_TO_TOP_LEFT ->
                floatArrayOf(x, y2, x, y, x2, y, x2, y2) to intArrayOf(bottomLeft, topLeft, topRight, bottomRight)

            RenderUtils.GradientDirection.LEFT_TO_RIGHT,
            RenderUtils.GradientDirection.BOTTOM_LEFT_TO_TOP_RIGHT ->
                floatArrayOf(x, y, x2, y, x2, y2, x, y2) to intArrayOf(topLeft, topRight, bottomRight, bottomLeft)

            RenderUtils.GradientDirection.TOP_LEFT_TO_BOTTOM_RIGHT ->
                floatArrayOf(x2, y, x2, y2, x, y2, x, y) to intArrayOf(topRight, bottomRight, bottomLeft, topLeft)
        }

        drawContext.guiRenderState.addGuiElement(
            GradientGUIRenderState(
                matrix,
                vertices,
                colors,
                colorPipeline,
                scissor,
            )
        )
    }

    @JvmOverloads
    fun drawSimpleCircleRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        radius: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        edges: Int = 32,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, radius, radius, RenderColor(red, green, blue, alpha).getLong(), edges, 0f, 0f, 0f
        )
    }

    @JvmOverloads
    fun drawSimpleCircleRGBAArray(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        radius: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        edges: Int = 32,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, radius, radius, RenderColor.fromIntArray(colorArray).getLongRGBA(), edges, 0f, 0f, 0f
        )
    }

    @JvmOverloads
    fun drawSimpleCircleRenderColor(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        radius: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        edges: Int = 32,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, radius, radius, color.getLongRGBA(), edges, 0f, 0f, 0f
        )
    }

    @JvmOverloads
    fun drawSimpleCircle(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        radius: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        edges: Int = 32,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, radius, radius, color, edges, 0f, 0f, 0f
        )
    }

    @JvmOverloads
    fun drawCircleRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        edges: Int = 32,
        rotationDegrees: Float = 0f,
        xRotationOffset: Float = 0f,
        yRotationOffset: Float = 0f,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, xScale, yScale, RenderColor(red, green, blue, alpha).getLong(), edges, rotationDegrees, xRotationOffset, yRotationOffset
        )
    }

    @JvmOverloads
    fun drawCircleRGBAArray(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        edges: Int = 32,
        rotationDegrees: Float = 0f,
        xRotationOffset: Float = 0f,
        yRotationOffset: Float = 0f,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, xScale, yScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), edges, rotationDegrees, xRotationOffset, yRotationOffset
        )
    }

    @JvmOverloads
    fun drawCircleRenderColor(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        edges: Int = 32,
        rotationDegrees: Float = 0f,
        xRotationOffset: Float = 0f,
        yRotationOffset: Float = 0f,
    ) {
        drawCircle(
            drawContext,
            xPosition, yPosition, xScale, yScale, color.getLongRGBA(), edges, rotationDegrees, xRotationOffset, yRotationOffset
        )
    }

    @JvmOverloads
    fun drawCircle(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        edges: Int = 32,
        rotationDegrees: Float = 0f,
        xRotationOffset: Float = 0f,
        yRotationOffset: Float = 0f,
    ) {
        if (edges <= 0 || (color and 0xFFL) == 0L) return
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && rotationDegrees == 0f) {
            val rx = abs(xScale)
            val ry = abs(yScale)
            if (isClippedByScissor(matrix, scissor, xPosition - rx, yPosition - ry, xPosition + rx, yPosition + ry)) return
        }
        val trig = circleTrig(edges)
        val edgePoints = ensureEdgeScratch((edges + 1) * 2)
        if (rotationDegrees == 0f) {
            for (i in 0..edges) {
                edgePoints[i * 2] = trig[i * 2] * xScale + xPosition
                edgePoints[i * 2 + 1] = trig[i * 2 + 1] * yScale + yPosition
            }
        } else {
            val rotationRadians = rotationDegrees * PI.toFloat() / 180f
            val cosR = cos(rotationRadians)
            val sinR = sin(rotationRadians)
            val baseX = xRotationOffset + xPosition
            val baseY = yRotationOffset + yPosition
            for (i in 0..edges) {
                val relX = trig[i * 2] * xScale - xRotationOffset
                val relY = trig[i * 2 + 1] * yScale - yRotationOffset
                edgePoints[i * 2] = relX * cosR - relY * sinR + baseX
                edgePoints[i * 2 + 1] = relX * sinR + relY * cosR + baseY
            }
        }

        addShape(drawContext, matrix, scissor, fan(xPosition + xRotationOffset, yPosition + yRotationOffset, edgePoints, edges + 1), color)
    }

    @JvmOverloads
    fun drawImageRGBA(
        drawContext: GuiGraphicsExtractor,
        image: Image,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
    ) {
        drawImage(
            drawContext,
            image, xPosition, yPosition, width, height, RenderColor(red, green, blue, alpha).getLong()
        )
    }

    @JvmOverloads
    fun drawImageRGBAArray(
        drawContext: GuiGraphicsExtractor,
        image: Image,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
    ) {
        drawImage(
            drawContext,
            image, xPosition, yPosition, width, height, RenderColor.fromIntArray(colorArray).getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawImageRenderColor(
        drawContext: GuiGraphicsExtractor,
        image: Image,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        color: RenderColor = RenderUtils.defaultRenderColor,
    ) {
        drawImage(
            drawContext,
            image, xPosition, yPosition, width, height, color.getLongRGBA()
        )
    }

    @JvmOverloads
    fun drawImage(
        drawContext: GuiGraphicsExtractor,
        image: Image,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        color: Long = RenderUtils.WHITE,
    ) {
        val texture = image.getTexture() ?: return
        if ((color and 0xFFL) == 0L) return
        val [drawWidth, drawHeight] = image.getImageSize(width, height)
        val x2 = xPosition + drawWidth
        val y2 = yPosition + drawHeight
        val scissor = drawContext.scissorStack.peek()
        val matrix = RenderUtils.guiMatrix(drawContext)
        if (scissor != null && isClippedByScissor(matrix, scissor, xPosition, yPosition, x2, y2)) return

        drawContext.guiRenderState.addGuiElement(
            TexturedGUIRenderState(
                matrix,
                floatArrayOf(xPosition, y2, x2, y2, x2, yPosition, xPosition, yPosition),
                IMAGE_UVS,
                RenderUtils.rgbaToArgb(color),
                texturedPipeline,
                scissor,
                //#if MC<26.4
                //$$TextureSetup.singleTexture(texture.textureView, imageSampler),
                //#else
                TextureSetup.singleTexture(texture.textureView(), imageSampler),
                //#endif
            )
        )
    }

    private companion object {
        val IMAGE_UVS = floatArrayOf(0f, 1f, 1f, 1f, 1f, 0f, 0f, 0f)
    }
}
