package org.zephy.zrenderlib

import net.minecraft.client.Minecraft
import net.minecraft.client.Options

object ZRenderLib : ClientModInitializer {
    const val MOD_ID = "zrenderlib"
    internal val images = mutableListOf<Image>()

    override fun onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register {
            synchronized(tasks) {
                tasks.removeAll {
                    if (it.delay-- <= 0) {
                        getMinecraft().submit(it.callback)
                        true
                    } else {
                        false
                    }
                }
            }
        }
    }

    private val tasks = mutableListOf<Task>()

    class Task(var delay: Int, val callback: () -> Unit)

    @JvmStatic
    fun getMinecraft(): Minecraft = Minecraft.getInstance()

    @JvmStatic
    fun getSettings(): Options = getMinecraft().options

    @JvmStatic
    fun getTime(): Long {
        return System.nanoTime() / 1_000_000
    }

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
        addTask(delay, callback)
    }

    fun addTask(delay: Int, callback: () -> Unit) {
        synchronized(tasks) {
            tasks.add(Task(delay, callback))
        }
    }

    //#if MC>=12110
    fun <T> synchronizedTask(task: () -> T): T {
        val mc = getMinecraft()
        if (mc.isSameThread) {
            return task()
        }

        val latch = java.util.concurrent.CountDownLatch(1)
        var result: T? = null

        mc.execute {
            try {
                result = task()
            } finally {
                latch.countDown()
            }
        }

        latch.await()
        return result!!
    }
}
