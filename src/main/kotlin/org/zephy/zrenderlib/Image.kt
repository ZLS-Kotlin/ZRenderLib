package org.zephy.zrenderlib

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

import net.minecraft.client.gui.GuiGraphicsExtractor
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.resources.Identifier
import org.lwjgl.system.MemoryUtil
import java.util.UUID

//#if MC<26.4
//$$import net.minecraft.client.renderer.texture.DynamicTexture
//#else
import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureResources
//#endif

class Image(var image: BufferedImage?) {
    private var texture: Texture? = null
    private var identifier: Identifier? = null

    init {
        ZRenderLib.images.add(this)

        if (ZRenderLib.getMinecraft().isSameThread) upload() else ZRenderLib.scheduleTask(callback = ::upload)
    }

    private fun upload() {
        val source = image
        if (texture == null && source != null) setTexture(bufferedImageToNativeTexture(source))
    }

    fun getIdentifier(): Identifier? = identifier
    //#if MC<26.4
    //$$fun getTexture(): DynamicTexture? = texture?.texture
    //#else
    fun getTexture(): TextureResources? = texture?.texture
    //#endif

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
        //#if MC<26.4
        //$$ZRenderLib.getMinecraft().textureManager.register(identifier!!, texture!!.texture)
        //#else
        ZRenderLib.getMinecraft().textureManager.registerProvider(identifier!!, ExternalTextureProvider(texture!!.texture))
        //#endif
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
        identifier = null
        texture = null
    }

    internal fun getIdOrRegister(): Identifier {
        if (identifier == null) {
            identifier = Identifier.fromNamespaceAndPath(ZRenderLib.MOD_ID, "image${nextIdentifierIndex++}")
            texture?.let {
                //#if MC<26.4
                //$$ZRenderLib.getMinecraft().textureManager.register(identifier!!, it.texture)
                //#else
                ZRenderLib.getMinecraft().textureManager.registerProvider(identifier!!, ExternalTextureProvider(it.texture))
                //#endif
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
    ) = apply {
        draw(
            drawContext,
            xPosition, yPosition, width, height, RenderUtils.RenderColor(red, green, blue, alpha).getLong()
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
    ) = apply {
        val [drawWidth, drawHeight] = getImageSize(width, height)
        if (texture == null) return@apply
        GUIRenderer.drawImage(
            drawContext,
            this, xPosition, yPosition, drawWidth, drawHeight, color
        )
    }

    //#if MC<26.4
    //$$data class Texture(val texture: DynamicTexture, val uniqueName: String)
    //#else
    data class Texture(val texture: TextureResources, val uniqueName: String)
    //#endif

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
            val width = image.width
            val height = image.height
            val argb = image.getRGB(0, 0, width, height, null, 0, width)
            val nativeImage = NativeImage(width, height, false)
            val pixels = MemoryUtil.memIntBuffer(nativeImage.pointer, width * height)
            for (i in argb.indices) {
                val c = argb[i]
                pixels.put(i, (c and 0xFF00FF00.toInt()) or ((c shr 16) and 0xFF) or ((c and 0xFF) shl 16))
            }

            val uniqueName = "image-${UUID.randomUUID()}"
            //#if MC<26.4
            //$$return Texture(DynamicTexture({ "${ZRenderLib.MOD_ID}:$uniqueName" }, nativeImage), uniqueName)
            //#else
            return Texture(TextureResources.from2dImage({ "${ZRenderLib.MOD_ID}:$uniqueName" }, nativeImage), uniqueName)
            //#endif
        }
    }
}
