package org.zephy.zrenderlib

import com.mojang.blaze3d.vertex.VertexConsumer
import kotlin.math.sqrt
import net.minecraft.client.renderer.rendertype.RenderType
import org.zephy.zrenderlib.RenderUtils.RenderColor

abstract class BaseWorldRenderer {
    @JvmOverloads
    fun drawStringRGBA(
        text: String,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        scale: Float = 1f,
        renderBackground: Boolean = false,
        centered: Boolean = false,
        textShadow: Boolean = true,
        disableDepth: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(text, xPosition, yPosition, zPosition, RenderColor(red, green, blue, alpha).getLong(), scale, renderBackground, centered, textShadow, disableDepth, maxWidth)
    }

    @JvmOverloads
    fun drawStringRGBAArray(
        text: String,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        scale: Float = 1f,
        renderBackground: Boolean = false,
        centered: Boolean = false,
        textShadow: Boolean = true,
        disableDepth: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(text, xPosition, yPosition, zPosition, RenderColor.fromIntArray(colorArray).getLongRGBA(), scale, renderBackground, centered, textShadow, disableDepth, maxWidth)
    }

    @JvmOverloads
    fun drawStringRenderColor(
        text: String,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        scale: Float = 1f,
        renderBackground: Boolean = false,
        centered: Boolean = false,
        textShadow: Boolean = true,
        disableDepth: Boolean = false,
        maxWidth: Int = 512,
    ) {
        drawString(text, xPosition, yPosition, zPosition, color.getLongRGBA(), scale, renderBackground, centered, textShadow, disableDepth, maxWidth)
    }

    abstract fun drawString(
        text: String,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        scale: Float = 1f,
        renderBackground: Boolean = false,
        centered: Boolean = false,
        textShadow: Boolean = true,
        disableDepth: Boolean = false,
        maxWidth: Int = 512
    )

    @JvmOverloads
    fun drawLineRGBA(
        startX: Float,
        startY: Float,
        startZ: Float,
        endX: Float,
        endY: Float,
        endZ: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawLine(startX, startY, startZ, endX, endY, endZ, RenderColor(red, green, blue, alpha).getLong(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawLineRGBAArray(
        startX: Float,
        startY: Float,
        startZ: Float,
        endX: Float,
        endY: Float,
        endZ: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawLine(startX, startY, startZ, endX, endY, endZ, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawLineRenderColor(
        startX: Float,
        startY: Float,
        startZ: Float,
        endX: Float,
        endY: Float,
        endZ: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawLine(startX, startY, startZ, endX, endY, endZ, color.getLongRGBA(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawLine(
        startX: Float,
        startY: Float,
        startZ: Float,
        endX: Float,
        endY: Float,
        endZ: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        Shape.begin(RenderLayers.lines(disableDepth), color, lineThickness)
        Shape.line(startX, startY, startZ, endX, endY, endZ)
        Shape.end()
    }

    @JvmOverloads
    fun drawSimpleWireframeCubeRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCubeRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCubeRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, color.getLongRGBA(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCube(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, color, disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeBoxRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeBoxRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeBoxRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, color.getLongRGBA(), disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeBox(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, color, disableDepth, wireframe = true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleSolidCubeRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSimpleSolidCubeRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSimpleSolidCubeRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, color.getLongRGBA(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSimpleSolidCube(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, size, size, size, color, disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSolidBoxRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSolidBoxRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSolidBoxRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, color.getLongRGBA(), disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawSolidBox(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, color, disableDepth, wireframe = false)
    }

    @JvmOverloads
    fun drawBoxRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawBoxRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawBoxRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawBox(xPosition, yPosition, zPosition, width, height, depth, color.getLongRGBA(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawBox(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        width: Float = 1f,
        height: Float = 1f,
        depth: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        val hw = width / 2f
        val hh = height / 2f
        val hd = depth / 2f

        if (wireframe) {
            Shape.begin(RenderLayers.lines(disableDepth), color, lineThickness)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.lineLocal(-hw, -hh, -hd, hw, -hh, -hd)
            Shape.lineLocal(hw, -hh, -hd, hw, -hh, hd)
            Shape.lineLocal(hw, -hh, hd, -hw, -hh, hd)
            Shape.lineLocal(-hw, -hh, hd, -hw, -hh, -hd)
            Shape.lineLocal(-hw, hh, -hd, hw, hh, -hd)
            Shape.lineLocal(hw, hh, -hd, hw, hh, hd)
            Shape.lineLocal(hw, hh, hd, -hw, hh, hd)
            Shape.lineLocal(-hw, hh, hd, -hw, hh, -hd)
            Shape.lineLocal(-hw, -hh, -hd, -hw, hh, -hd)
            Shape.lineLocal(hw, -hh, -hd, hw, hh, -hd)
            Shape.lineLocal(hw, -hh, hd, hw, hh, hd)
            Shape.lineLocal(-hw, -hh, hd, -hw, hh, hd)
        } else {
            Shape.begin(RenderLayers.quads(disableDepth), color)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.quadLocal(-hw, -hh, -hd, -hw, hh, -hd, hw, hh, -hd, hw, -hh, -hd)
            Shape.quadLocal(-hw, -hh, hd, hw, -hh, hd, hw, hh, hd, -hw, hh, hd)
            Shape.quadLocal(-hw, -hh, -hd, -hw, -hh, hd, -hw, hh, hd, -hw, hh, -hd)
            Shape.quadLocal(hw, -hh, -hd, hw, hh, -hd, hw, hh, hd, hw, -hh, hd)
            Shape.quadLocal(-hw, -hh, -hd, hw, -hh, -hd, hw, -hh, hd, -hw, -hh, hd)
            Shape.quadLocal(-hw, hh, -hd, -hw, hh, hd, hw, hh, hd, hw, hh, -hd)
        }
        Shape.end()
    }

    @JvmOverloads
    fun drawSimpleSolidSphereRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidSphereRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidSphereRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, color.getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidSphere(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, color, segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidSphereRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidSphereRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidSphereRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidSphere(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 32,
        disableDepth: Boolean = false,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, color, segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleWireframeSphereRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeSphereRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeSphereRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, color.getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeSphere(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, radius, radius, radius, color, segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeSphereRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeSphereRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeSphereRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeSphere(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 32,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, color, segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSphereRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 32,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSphereRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 32,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSphereRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 32,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawSphere(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSphere(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 32,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        val cache = RenderUtils.getTrigCache(segments)
        val sinPhi = cache.sinPhi
        val cosPhi = cache.cosPhi
        val cosTheta = cache.cosTheta
        val sinTheta = cache.sinTheta
        val lonCount = segments * 2

        if (wireframe) {
            Shape.begin(RenderLayers.lines(disableDepth), color, lineThickness)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.drawSphereWireframe(xScale, yScale, zScale, sinPhi, cosPhi, cosTheta, sinTheta, segments, lonCount)
        } else {
            Shape.begin(RenderLayers.quads(disableDepth), color)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.drawSphereSolid(xScale, yScale, zScale, sinPhi, cosPhi, cosTheta, sinTheta, segments, lonCount)
        }
        Shape.end()
    }

    @JvmOverloads
    fun drawSolidConeRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidConeRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidConeRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color.getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidCone(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color, segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawWireframeConeRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeConeRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeConeRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color.getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeCone(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color, segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawConeRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawConeRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawConeRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color.getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawCone(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, 0f, radius, height, color, segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleSolidCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color.getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color, segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, color.getLongRGBA(), segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, color, segments, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleWireframeCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color.getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframeCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color, segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, color.getLongRGBA(), segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframeCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, color, segments, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color.getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        radius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, radius, radius, height, color, segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawCylinderRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor(red, green, blue, alpha).getLong(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawCylinderRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, RenderColor.fromIntArray(colorArray).getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawCylinderRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawCylinder(xPosition, yPosition, zPosition, topRadius, bottomRadius, height, color.getLongRGBA(), segments, disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawCylinder(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        topRadius: Float = 1f,
        bottomRadius: Float = 1f,
        height: Float = 2f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        segments: Int = 64,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        Shape.ensureCylinderScratch(segments + 1)
        val bottomX = Shape.bottomX
        val bottomZ = Shape.bottomZ
        val topX = Shape.topX
        val topZ = Shape.topZ

        val cache = RenderUtils.getTrigCache(segments)
        val cosTheta = cache.cosTheta
        val sinTheta = cache.sinTheta
        val twoSeg = segments * 2
        for (i in 0..segments) {
            val thetaIndex = (i * 2) % twoSeg
            val cosA = cosTheta[thetaIndex]
            val sinA = sinTheta[thetaIndex]

            bottomX[i] = bottomRadius * cosA
            bottomZ[i] = bottomRadius * sinA
            topX[i] = topRadius * cosA
            topZ[i] = topRadius * sinA
        }

        if (wireframe) {
            Shape.begin(RenderLayers.lines(disableDepth), color, lineThickness)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            for (i in 0 until segments) {
                Shape.lineLocal(topX[i], height, topZ[i], topX[i + 1], height, topZ[i + 1])
                Shape.lineLocal(bottomX[i], 0f, bottomZ[i], bottomX[i + 1], 0f, bottomZ[i + 1])
                Shape.lineLocal(topX[i], height, topZ[i], bottomX[i], 0f, bottomZ[i])
                if (bottomRadius > 0f) Shape.lineLocal(0f, 0f, 0f, bottomX[i], 0f, bottomZ[i])
                if (topRadius > 0f) Shape.lineLocal(0f, height, 0f, topX[i], height, topZ[i])
            }
        } else {
            Shape.begin(RenderLayers.quads(disableDepth), color)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            for (i in 0 until segments) {
                Shape.quadLocal(
                    bottomX[i], 0f, bottomZ[i],
                    bottomX[i + 1], 0f, bottomZ[i + 1],
                    topX[i + 1], height, topZ[i + 1],
                    topX[i], height, topZ[i],
                )
            }
            if (bottomRadius > 0f) Shape.discLocal(0f, bottomX, bottomZ, segments)
            if (topRadius > 0f) Shape.discLocal(height, topX, topZ, segments)
        }
        Shape.end()
    }

    @JvmOverloads
    fun drawSimpleSolidPyramidRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, RenderColor(red, green, blue, alpha).getLong(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidPyramidRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidPyramidRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, color.getLongRGBA(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleSolidPyramid(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, color, disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidPyramidRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidPyramidRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidPyramidRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), disableDepth, false)
    }

    @JvmOverloads
    fun drawSolidPyramid(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, color, disableDepth, false)
    }

    @JvmOverloads
    fun drawSimpleWireframePyramidRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, RenderColor(red, green, blue, alpha).getLong(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframePyramidRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframePyramidRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, color.getLongRGBA(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawSimpleWireframePyramid(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        size: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, size, size, size, color, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframePyramidRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframePyramidRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframePyramidRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawWireframePyramid(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, color, disableDepth, true, lineThickness)
    }

    @JvmOverloads
    fun drawPyramidRGBA(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor(red, green, blue, alpha).getLong(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawPyramidRGBAArray(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawPyramidRenderColor(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawPyramid(xPosition, yPosition, zPosition, xScale, yScale, zScale, color.getLongRGBA(), disableDepth, wireframe, lineThickness)
    }

    @JvmOverloads
    fun drawPyramid(
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        xScale: Float = 1f,
        yScale: Float = 1f,
        zScale: Float = 1f,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        wireframe: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        val halfX = xScale / 2f
        val halfZ = zScale / 2f

        if (wireframe) {
            Shape.begin(RenderLayers.lines(disableDepth), color, lineThickness)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.lineLocal(-halfX, 0f, -halfZ, halfX, 0f, -halfZ)
            Shape.lineLocal(halfX, 0f, -halfZ, halfX, 0f, halfZ)
            Shape.lineLocal(halfX, 0f, halfZ, -halfX, 0f, halfZ)
            Shape.lineLocal(-halfX, 0f, halfZ, -halfX, 0f, -halfZ)
            Shape.lineLocal(-halfX, 0f, -halfZ, 0f, yScale, 0f)
            Shape.lineLocal(halfX, 0f, -halfZ, 0f, yScale, 0f)
            Shape.lineLocal(halfX, 0f, halfZ, 0f, yScale, 0f)
            Shape.lineLocal(-halfX, 0f, halfZ, 0f, yScale, 0f)
        } else {
            Shape.begin(RenderLayers.triangles(disableDepth), color)
            Shape.setOrigin(xPosition, yPosition, zPosition)
            Shape.triangleLocal(-halfX, 0f, -halfZ, halfX, 0f, -halfZ, halfX, 0f, halfZ)
            Shape.triangleLocal(-halfX, 0f, -halfZ, halfX, 0f, halfZ, -halfX, 0f, halfZ)
            Shape.triangleLocal(0f, yScale, 0f, -halfX, 0f, -halfZ, halfX, 0f, -halfZ)
            Shape.triangleLocal(0f, yScale, 0f, halfX, 0f, -halfZ, halfX, 0f, halfZ)
            Shape.triangleLocal(0f, yScale, 0f, halfX, 0f, halfZ, -halfX, 0f, halfZ)
            Shape.triangleLocal(0f, yScale, 0f, -halfX, 0f, halfZ, -halfX, 0f, -halfZ)
        }
        Shape.end()
    }

    @JvmOverloads
    fun drawTracerRGBA(
        partialTicks: Float,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawTracer(partialTicks, xPosition, yPosition, zPosition, RenderColor(red, green, blue, alpha).getLong(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawTracerRGBAArray(
        partialTicks: Float,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        colorArray: IntArray = intArrayOf(255, 255, 255, 255),
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawTracer(partialTicks, xPosition, yPosition, zPosition, RenderColor.fromIntArray(colorArray).getLongRGBA(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawTracerRenderColor(
        partialTicks: Float,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: RenderColor = RenderUtils.defaultRenderColor,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        drawTracer(partialTicks, xPosition, yPosition, zPosition, color.getLongRGBA(), disableDepth, lineThickness)
    }

    @JvmOverloads
    fun drawTracer(
        partialTicks: Float,
        xPosition: Float,
        yPosition: Float,
        zPosition: Float,
        color: Long = RenderUtils.colorized ?: RenderUtils.WHITE,
        disableDepth: Boolean = false,
        lineThickness: Float = 1f,
    ) {
        val camera = RenderUtils.getCamera()
        val lookVec = camera.forwardVector()
        val startPos = RenderUtils.getCameraPos(camera).add(lookVec.x().toDouble(), lookVec.y().toDouble(), lookVec.z().toDouble())
        drawLine(startPos.x.toFloat(), startPos.y.toFloat(), startPos.z.toFloat(), xPosition, yPosition, zPosition, color, disableDepth, lineThickness)
    }

    private object Shape {
        private lateinit var consumer: VertexConsumer
        private var m00 = 1f; private var m01 = 0f; private var m02 = 0f
        private var m10 = 0f; private var m11 = 1f; private var m12 = 0f
        private var m20 = 0f; private var m21 = 0f; private var m22 = 1f
        private var m30 = 0f; private var m31 = 0f; private var m32 = 0f
        private var nm00 = 1f; private var nm01 = 0f; private var nm02 = 0f
        private var nm10 = 0f; private var nm11 = 1f; private var nm12 = 0f
        private var nm20 = 0f; private var nm21 = 0f; private var nm22 = 1f
        private var cameraX = 0.0
        private var cameraY = 0.0
        private var cameraZ = 0.0
        private var originX = 0f
        private var originY = 0f
        private var originZ = 0f
        private var color = 0
        private var lineWidth = 1f

        var bottomX = FloatArray(65)
        var bottomZ = FloatArray(65)
        var topX = FloatArray(65)
        var topZ = FloatArray(65)

        private var sphereX0 = FloatArray(65)
        private var sphereY0 = FloatArray(65)
        private var sphereZ0 = FloatArray(65)
        private var sphereX1 = FloatArray(65)
        private var sphereY1 = FloatArray(65)
        private var sphereZ1 = FloatArray(65)

        fun ensureCylinderScratch(size: Int) {
            if (bottomX.size < size) {
                bottomX = FloatArray(size)
                bottomZ = FloatArray(size)
                topX = FloatArray(size)
                topZ = FloatArray(size)
            }
        }

        private fun ensureSphereScratch(size: Int) {
            if (sphereX0.size < size) {
                sphereX0 = FloatArray(size)
                sphereY0 = FloatArray(size)
                sphereZ0 = FloatArray(size)
                sphereX1 = FloatArray(size)
                sphereY1 = FloatArray(size)
                sphereZ1 = FloatArray(size)
            }
        }

        private fun fillSphereRing(
            dstX: FloatArray, dstY: FloatArray, dstZ: FloatArray,
            xScale: Float, yScale: Float, zScale: Float,
            sinP: Float, cosP: Float,
            cosTheta: FloatArray, sinTheta: FloatArray,
            lonCount: Int,
        ) {
            val y = yScale * cosP
            val bx = m10 * y + originX
            val by = m11 * y + originY
            val bz = m12 * y + originZ
            val xs = xScale * sinP
            val zs = zScale * sinP
            val m00x = m00 * xs; val m20z = m20 * zs
            val m01x = m01 * xs; val m21z = m21 * zs
            val m02x = m02 * xs; val m22z = m22 * zs
            for (lon in 0 until lonCount) {
                val ct = cosTheta[lon]
                val st = sinTheta[lon]
                dstX[lon] = m00x * ct + m20z * st + bx
                dstY[lon] = m01x * ct + m21z * st + by
                dstZ[lon] = m02x * ct + m22z * st + bz
            }
            dstX[lonCount] = dstX[0]
            dstY[lonCount] = dstY[0]
            dstZ[lonCount] = dstZ[0]
        }

        fun drawSphereSolid(
            xScale: Float, yScale: Float, zScale: Float,
            sinPhi: FloatArray, cosPhi: FloatArray,
            cosTheta: FloatArray, sinTheta: FloatArray,
            segments: Int, lonCount: Int,
        ) {
            ensureSphereScratch(lonCount + 1)
            var prevX = sphereX0; var prevY = sphereY0; var prevZ = sphereZ0
            var currX = sphereX1; var currY = sphereY1; var currZ = sphereZ1
            val c = consumer
            val col = color

            fillSphereRing(prevX, prevY, prevZ, xScale, yScale, zScale, sinPhi[0], cosPhi[0], cosTheta, sinTheta, lonCount)
            for (phi in 1..segments) {
                fillSphereRing(currX, currY, currZ, xScale, yScale, zScale, sinPhi[phi], cosPhi[phi], cosTheta, sinTheta, lonCount)
                for (theta in 0 until lonCount) {
                    val next = theta + 1
                    c.addVertex(prevX[theta], prevY[theta], prevZ[theta]).setColor(col)
                    c.addVertex(currX[theta], currY[theta], currZ[theta]).setColor(col)
                    c.addVertex(currX[next], currY[next], currZ[next]).setColor(col)
                    c.addVertex(prevX[next], prevY[next], prevZ[next]).setColor(col)
                }
                val tx = prevX; prevX = currX; currX = tx
                val ty = prevY; prevY = currY; currY = ty
                val tz = prevZ; prevZ = currZ; currZ = tz
            }
        }

        fun drawSphereWireframe(
            xScale: Float, yScale: Float, zScale: Float,
            sinPhi: FloatArray, cosPhi: FloatArray,
            cosTheta: FloatArray, sinTheta: FloatArray,
            segments: Int, lonCount: Int,
        ) {
            ensureSphereScratch(lonCount + 1)
            var prevX = sphereX0; var prevY = sphereY0; var prevZ = sphereZ0
            var currX = sphereX1; var currY = sphereY1; var currZ = sphereZ1
            val c = consumer
            val col = color
            val lw = lineWidth

            fillSphereRing(prevX, prevY, prevZ, xScale, yScale, zScale, sinPhi[0], cosPhi[0], cosTheta, sinTheta, lonCount)
            for (lat in 1..segments) {
                fillSphereRing(currX, currY, currZ, xScale, yScale, zScale, sinPhi[lat], cosPhi[lat], cosTheta, sinTheta, lonCount)

                for (lon in 0 until lonCount) {
                    val x1 = prevX[lon]; val y1 = prevY[lon]; val z1 = prevZ[lon]
                    val x2 = currX[lon]; val y2 = currY[lon]; val z2 = currZ[lon]
                    val dx = x2 - x1; val dy = y2 - y1; val dz = z2 - z1
                    val lenSq = dx * dx + dy * dy + dz * dz
                    val invLen = if (lenSq > 0f) 1f / sqrt(lenSq) else 0f
                    val nx = dx * invLen; val ny = dy * invLen; val nz = dz * invLen
                    c.addVertex(x1, y1, z1).setColor(col).setLineWidth(lw).setNormal(nx, ny, nz)
                    c.addVertex(x2, y2, z2).setColor(col).setLineWidth(lw).setNormal(nx, ny, nz)
                }

                if (lat < segments) {
                    for (lon in 0 until lonCount) {
                        val next = lon + 1
                        val x1 = currX[lon]; val y1 = currY[lon]; val z1 = currZ[lon]
                        val x2 = currX[next]; val y2 = currY[next]; val z2 = currZ[next]
                        val dx = x2 - x1; val dy = y2 - y1; val dz = z2 - z1
                        val lenSq = dx * dx + dy * dy + dz * dz
                        val invLen = if (lenSq > 0f) 1f / sqrt(lenSq) else 0f
                        val nx = dx * invLen; val ny = dy * invLen; val nz = dz * invLen
                        c.addVertex(x1, y1, z1).setColor(col).setLineWidth(lw).setNormal(nx, ny, nz)
                        c.addVertex(x2, y2, z2).setColor(col).setLineWidth(lw).setNormal(nx, ny, nz)
                    }
                }

                val tx = prevX; prevX = currX; currX = tx
                val ty = prevY; prevY = currY; currY = ty
                val tz = prevZ; prevZ = currZ; currZ = tz
            }
        }

        fun begin(layer: RenderType, colorRGBA: Long, lineWidth: Float = 1f) {
            consumer = RenderUtils.vertexConsumer(layer, merge = true)
            val entry = RenderUtils.matrixStack.peek()
            val pose = entry.model
            m00 = pose.m00(); m01 = pose.m01(); m02 = pose.m02()
            m10 = pose.m10(); m11 = pose.m11(); m12 = pose.m12()
            m20 = pose.m20(); m21 = pose.m21(); m22 = pose.m22()
            m30 = pose.m30(); m31 = pose.m31(); m32 = pose.m32()
            val norm = entry.normal
            nm00 = norm.m00(); nm01 = norm.m01(); nm02 = norm.m02()
            nm10 = norm.m10(); nm11 = norm.m11(); nm12 = norm.m12()
            nm20 = norm.m20(); nm21 = norm.m21(); nm22 = norm.m22()
            val camera = RenderUtils.getCameraPos()
            cameraX = camera.x
            cameraY = camera.y
            cameraZ = camera.z
            originX = m30
            originY = m31
            originZ = m32
            color = RenderUtils.rgbaToArgb(colorRGBA)
            this.lineWidth = lineWidth
        }

        fun setOrigin(x: Float, y: Float, z: Float) {
            val rx = (x - cameraX).toFloat()
            val ry = (y - cameraY).toFloat()
            val rz = (z - cameraZ).toFloat()
            originX = m00 * rx + m10 * ry + m20 * rz + m30
            originY = m01 * rx + m11 * ry + m21 * rz + m31
            originZ = m02 * rx + m12 * ry + m22 * rz + m32
        }

        fun end() {
            RenderUtils.colorized = RenderUtils.WHITE
            RenderUtils.submit()
        }

        private fun vertexLocal(x: Float, y: Float, z: Float): VertexConsumer =
            consumer.addVertex(
                m00 * x + m10 * y + m20 * z + originX,
                m01 * x + m11 * y + m21 * z + originY,
                m02 * x + m12 * y + m22 * z + originZ,
            ).setColor(color)

        fun line(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float) {
            setOrigin(x1, y1, z1)
            lineLocal(0f, 0f, 0f, x2 - x1, y2 - y1, z2 - z1)
        }

        fun lineLocal(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float) {
            val dx = x2 - x1
            val dy = y2 - y1
            val dz = z2 - z1
            val lenSq = dx * dx + dy * dy + dz * dz
            val invLen = if (lenSq > 0f) 1f / sqrt(lenSq) else 0f
            val nx = dx * invLen
            val ny = dy * invLen
            val nz = dz * invLen
            val tnx = nm00 * nx + nm10 * ny + nm20 * nz
            val tny = nm01 * nx + nm11 * ny + nm21 * nz
            val tnz = nm02 * nx + nm12 * ny + nm22 * nz
            vertexLocal(x1, y1, z1).setLineWidth(lineWidth).setNormal(tnx, tny, tnz)
            vertexLocal(x2, y2, z2).setLineWidth(lineWidth).setNormal(tnx, tny, tnz)
        }

        fun triangleLocal(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float, x3: Float, y3: Float, z3: Float) {
            vertexLocal(x1, y1, z1)
            vertexLocal(x2, y2, z2)
            vertexLocal(x3, y3, z3)
        }

        fun quadLocal(
            x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float,
            x3: Float, y3: Float, z3: Float, x4: Float, y4: Float, z4: Float,
        ) {
            vertexLocal(x1, y1, z1)
            vertexLocal(x2, y2, z2)
            vertexLocal(x3, y3, z3)
            vertexLocal(x4, y4, z4)
        }

        fun discLocal(y: Float, edgeX: FloatArray, edgeZ: FloatArray, segments: Int) {
            var i = 0
            while (i < segments) {
                val far = if (i + 1 < segments) i + 2 else i + 1
                vertexLocal(0f, y, 0f)
                vertexLocal(edgeX[far], y, edgeZ[far])
                vertexLocal(edgeX[far - 1], y, edgeZ[far - 1])
                vertexLocal(edgeX[i], y, edgeZ[i])
                i += 2
            }
        }
    }
}
