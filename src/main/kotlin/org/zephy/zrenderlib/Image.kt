package org.zephy.zrenderlib

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

import java.nio.ByteBuffer
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.texture.DynamicTexture
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.resources.Identifier
import org.lwjgl.system.MemoryUtil
import java.io.ByteArrayOutputStream
import java.util.UUID

class Image(var image: BufferedImage?) {
    private var texture: Texture? = null
    private var identifier: Identifier? = null

    init {
        ZRenderLib.images.add(this)

        ZRenderLib.scheduleTask {
            val source = image
            if (texture == null && source != null) setTexture(bufferedImageToNativeTexture(source))
        }
    }

    fun getIdentifier(): Identifier? = identifier
    fun getTexture(): DynamicTexture? = texture?.texture

    fun isReady(): Boolean = texture != null
    private val textureWidth = image?.width ?: 0
    private val textureHeight = image?.height ?: 0
    private val aspectRatio = if (textureHeight != 0) textureHeight.toFloat() / textureWidth else 0f

    fun getTextureWidth(): Int = textureWidth
    fun getTextureHeight(): Int = textureHeight

    fun setTexture(tex: Texture?) {
        releaseTexture()
        texture = tex
        if (texture == null) return
        if (identifier == null) {
            identifier = Identifier.fromNamespaceAndPath(ZRenderLib.MOD_ID, texture!!.uniqueName)
        }
        ZRenderLib.getMinecraft().textureManager.register(identifier!!, texture!!.texture)
    }

    fun destroy() {
        releaseTexture()
        image = null
    }

    private fun releaseTexture() {
        if (identifier != null) {
            ZRenderLib.getMinecraft().textureManager.release(identifier!!)
        }
        texture?.texture?.close()
        texture?.buffer?.let(MemoryUtil::memFree)
        identifier = null
        texture = null
    }

    internal fun getIdOrRegister(): Identifier {
        if (identifier == null) {
            identifier = Identifier.fromNamespaceAndPath(ZRenderLib.MOD_ID, "image${nextIdentifierIndex++}")
            texture?.let {
                ZRenderLib.getMinecraft().textureManager.register(identifier!!, it.texture)
            }
        }
        return identifier!!
    }

    fun getImageSize(
        width: Float? = null,
        height: Float? = null,
    ): Pair<Float, Float> {
        return when {
            width == null && height == null -> textureWidth.toFloat() to textureHeight.toFloat()
            width == null -> height!! / aspectRatio to height
            height == null -> width to width * aspectRatio
            else -> width to height
        }
    }

    @JvmOverloads
    fun drawRGBA(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        red: Int = 255,
        green: Int = 255,
        blue: Int = 255,
        alpha: Int = 255,
        zOffset: Float = 0f,
    ) = apply {
        draw(
            drawContext,
            xPosition, yPosition, width, height, RenderUtils.RGBAColor(red, green, blue, alpha).getLong(), zOffset
        )
    }

    @JvmOverloads
    fun draw(
        drawContext: GuiGraphicsExtractor,
        xPosition: Float,
        yPosition: Float,
        width: Float? = null,
        height: Float? = null,
        color: Long = RenderUtils.WHITE,
        zOffset: Float = 0f,
    ) = apply {
        val (drawWidth, drawHeight) = getImageSize(width, height)
        if (texture == null) return@apply
        GUIRenderer.drawImage(
            drawContext,
            this, xPosition, yPosition, drawWidth, drawHeight, color, zOffset
        )
    }

    data class Texture(val texture: DynamicTexture, val buffer: ByteBuffer, val uniqueName: String)

    companion object {
        private var nextIdentifierIndex = 0

        @JvmStatic
        fun fromFile(file: File): Image {
            val bufferedImage = ImageIO.read(file) ?: throw IllegalArgumentException("Could not read image file.")
            val newImage = Image(bufferedImage)
            return newImage
        }
        @JvmStatic
        fun fromFile(file: String) = fromFile(File(file))

        @JvmStatic
        fun bufferedImageToNativeTexture(image: BufferedImage): Texture {
            return ByteArrayOutputStream().use {
                ImageIO.write(image, "png", it)
                val buffer = MemoryUtil.memAlloc(it.size())
                buffer.put(it.toByteArray())
                buffer.rewind()

                val uniqueName = "image-${UUID.randomUUID()}"
                Texture(
                    DynamicTexture({ "${ZRenderLib.MOD_ID}:$uniqueName" }, NativeImage.read(buffer)),
                    buffer,
                    uniqueName,
                )
            }
        }
    }
}
