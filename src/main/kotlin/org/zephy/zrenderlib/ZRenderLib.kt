package org.zephy.zrenderlib

import net.minecraft.client.Minecraft
import net.minecraft.client.Options
import org.zephy.zcore.ZCore

object ZRenderLib {
    const val MOD_ID = "zrenderlib"
    internal val images = mutableListOf<Image>()

    private val tasks = mutableListOf<Task>()

    class Task(var delay: Int, val callback: () -> Unit)

    @JvmStatic
    fun getMinecraft(): Minecraft = ZCore.getMinecraft()

    @JvmStatic
    fun getSettings(): Options = ZCore.getSettings()

    @JvmStatic
    fun getTime(): Long = ZCore.getTime()

    private var guiScaleValue: Int
        get() = getSettings().guiScale().get()
        set(value) { getSettings().guiScale().set(value) }

    @JvmStatic
    var guiScale: Int
        get() = guiScaleValue
        set(value) {
            guiScaleValue = value
        }

    fun getImages(): List<Image> = images

    fun destroyImages() {
        images.forEach(Image::destroy)
    }

    fun clearImages() {
        images.clear()
    }

    @JvmStatic
    @JvmOverloads
    fun scheduleTask(delay: Int = 0, callback: () -> Unit) {
        ZCore.scheduleTask(delay, callback)
    }
}
