package org.zephy.zrenderlib

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.network.chat.Component
import org.zephy.zkeys.KeyModifiers
import org.zephy.zkeys.toInt
import org.zephy.zkeys.toModifiers

abstract class UScreen(
    val restoreCurrentGuiOnClose: Boolean = false,
    open var newGuiScale: Int = -1,
    open var unlocalizedName: String? = null
) : Screen(Component.translatable(unlocalizedName ?: "")) {
    @JvmOverloads
    constructor(
        restoreCurrentGuiOnClose: Boolean = false,
        newGuiScale: Int = -1,
    ) : this(restoreCurrentGuiOnClose, newGuiScale, null)

    private var guiScaleToRestore = -1
    private var restoringGuiScale = false
    private val screenToRestore: Screen? = if (restoreCurrentGuiOnClose) currentScreen else null
    private var suppressBackground = true

    private var renderer: Renderer? = null

    private var drawContexts = mutableListOf<GuiGraphicsExtractor>()
    private inline fun withDrawContext(matrixStack: UMatrixStack, block: (GuiGraphicsExtractor) -> Unit) {
        val context = drawContexts.last()
        context.pose().pushMatrix()
        matrixStack.to3x2Joml(context.pose())
        block(context)
        context.pose().popMatrix()
    }

    private var lastClick = 0L
    private var lastDraggedDx = -1.0
    private var lastDraggedDy = -1.0
    private var lastScrolledX = -1.0
    private var lastScrolledY = -1.0
    private var lastScrolledDX = 0.0

    final override fun init() {
        updateGuiScale()
        initScreen(width, height)
    }

    override fun getTitle(): Component = Component.translatable(unlocalizedName ?: "")

    //#if MC>=26.4
    //$$final override fun extractRenderState(context: GuiGraphicsExtractor) {
    //$$    val mouseX = context.mouseX()
    //$$    val mouseY = context.mouseY()
    //$$    val delta = context.partialTicks()
    //#else
    final override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
    //#endif
        drawContexts.add(context)
        try {
            val renderer = renderer ?: uCreateRenderer()?.also { renderer = it }
            if (renderer != null) {
                val renderState = uExtractRenderState(mouseX, mouseY, delta)
                superDrawScreen(UMatrixStack(context.pose()), mouseX, mouseY, delta)
                if (renderState.background) {
                    onDrawBackground(UMatrixStack(context.pose()), 0)
                }
                RenderUtils.drawTexture(context, renderer.render(renderState))
                return
            }

            suppressBackground = false
            onDrawScreen(UMatrixStack(context.pose()), mouseX, mouseY, delta)
        } finally {
            suppressBackground = true
            drawContexts.removeLast()
        }
    }

    private var orgKeyInput: KeyEvent? = null

    final override fun keyPressed(input: KeyEvent): Boolean {
        orgKeyInput = input
        onKeyPressed(input.key, 0.toChar(), input.modifiers.toModifiers())
        orgKeyInput = null
        return false
    }

    final override fun keyReleased(input: KeyEvent): Boolean {
        orgKeyInput = input
        onKeyReleased(input.key, 0.toChar(), input.modifiers.toModifiers())
        orgKeyInput = null
        return false
    }

    private fun keyEvent(keyCode: Int, modifiers: KeyModifiers?): KeyEvent {
        val org = orgKeyInput?.takeIf { it.key == keyCode }
        //#if MC>=26.4
        //$$return KeyEvent(keyCode, org?.keycode ?: 0, modifiers.toInt(), org?.repeat ?: false)
        //#elseif MC>=26.3
        return KeyEvent(keyCode, org?.keycode ?: 0, modifiers.toInt())
        //#else
        //$$return KeyEvent(keyCode, org?.scancode ?: 0, modifiers.toInt())
        //#endif
    }

    final override fun charTyped(input: CharacterEvent): Boolean {
        val codepoint = input.codepoint
        val modifiers = 0.toModifiers()
        if (Character.isBmpCodePoint(codepoint)) {
            onKeyPressed(0, input.codepoint.toChar(), modifiers)
        } else if (Character.isValidCodePoint(codepoint)) {
            onKeyPressed(0, Character.highSurrogate(input.codepoint), modifiers)
            onKeyPressed(0, Character.lowSurrogate(input.codepoint), modifiers)
        }
        return false
    }

    private var lastMouseInput: MouseButtonInfo? = null
    private var lastDoubled: Boolean? = null

    final override fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
        lastMouseInput = click.buttonInfo
        lastDoubled = doubled
        onMouseClicked(click.x, click.y, click.button())
        lastMouseInput = null
        lastDoubled = null
        return false
    }

    final override fun mouseReleased(click: MouseButtonEvent): Boolean {
        lastMouseInput = click.buttonInfo
        onMouseReleased(click.x, click.y, click.button())
        lastMouseInput = null
        return false
    }

    override fun mouseDragged(click: MouseButtonEvent, offsetX: Double, offsetY: Double): Boolean {
        lastMouseInput = click.buttonInfo
        lastDraggedDx = offsetX
        lastDraggedDy = offsetY
        onMouseDragged(click.x, click.y, click.button(), ZRenderLib.getTime() - lastClick)
        lastMouseInput = null
        return false
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, delta: Double): Boolean {
        lastScrolledDX = horizontalAmount
        lastScrolledX = mouseX
        lastScrolledY = mouseY
        onMouseScrolled(mouseX, mouseY, horizontalAmount, delta)
        return false
    }

    final override fun tick(): Unit = onTick()

    final override fun onClose() {
        renderer?.close()
        renderer = null
        onScreenClose()
        restoreGuiScale()
    }

    private var lastBackgroundMouseX = 0
    private var lastBackgroundMouseY = 0
    private var lastBackgroundDelta = 0f

    //#if MC>=26.4
    //$$final override fun extractBackground(context: GuiGraphicsExtractor) {
    //#else
    final override fun extractBackground(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        lastBackgroundMouseX = mouseX
        lastBackgroundMouseY = mouseY
        lastBackgroundDelta = delta
    //#endif
        if (suppressBackground) return
        drawContexts.add(context)
        onDrawBackground(UMatrixStack(context.pose()), 0)
        drawContexts.removeLast()
    }

    fun restorePreviousScreen() {
        displayScreen(screenToRestore)
    }

    open fun updateGuiScale() {
        if (newGuiScale != -1 && !restoringGuiScale) {
            if (guiScaleToRestore == -1) {
                guiScaleToRestore = ZRenderLib.guiScale
            }
            ZRenderLib.guiScale = newGuiScale
            width = ZRenderLib.getMinecraft().window.guiScaledWidth
            height = ZRenderLib.getMinecraft().window.guiScaledHeight
        }
    }

    private fun restoreGuiScale() {
        if (guiScaleToRestore != -1) {
            restoringGuiScale = true
            ZRenderLib.guiScale = guiScaleToRestore
            restoringGuiScale = false
            guiScaleToRestore = -1
        }
    }

    open fun initScreen(width: Int, height: Int) {
        super.init()
    }

    interface Renderer : AutoCloseable {
        fun render(state: RenderState): TemporaryTextureAllocator.TextureAllocation
    }

    interface RenderState {
        val background: Boolean
    }

    open fun uCreateRenderer(): Renderer? = null

    open fun uExtractRenderState(mouseX: Int, mouseY: Int, partialTicks: Float): RenderState = throw NotImplementedError()

    open fun onDrawScreen(matrixStack: UMatrixStack, mouseX: Int, mouseY: Int, partialTicks: Float) {
        superDrawScreen(matrixStack, mouseX, mouseY, partialTicks)
    }

    private fun superDrawScreen(matrixStack: UMatrixStack, mouseX: Int, mouseY: Int, partialTicks: Float) {
        withDrawContext(matrixStack) { drawContext ->
            //#if MC>=26.4
            //$$super.extractRenderState(drawContext)
            //#else
            super.extractRenderState(drawContext, mouseX, mouseY, partialTicks)
            //#endif
        }
    }

    open fun onKeyPressed(keyCode: Int, typedChar: Char, modifiers: KeyModifiers?) {
        if (keyCode != 0) {
            super.keyPressed(keyEvent(keyCode, modifiers))
        }
        if (typedChar != 0.toChar()) {
            super.charTyped(CharacterEvent(typedChar.code))
        }
    }

    open fun onKeyReleased(keyCode: Int, typedChar: Char, modifiers: KeyModifiers?) {
        if (keyCode != 0) {
            super.keyReleased(keyEvent(keyCode, modifiers))
        }
    }

    open fun onMouseClicked(mouseX: Double, mouseY: Double, mouseButton: Int) {
        lastClick = ZRenderLib.getTime()
        super.mouseClicked(MouseButtonEvent(mouseX, mouseY, MouseButtonInfo(mouseButton, lastMouseInput?.modifiers ?: 0)), lastDoubled ?: false)
    }

    open fun onMouseReleased(mouseX: Double, mouseY: Double, state: Int) {
        super.mouseReleased(MouseButtonEvent(mouseX, mouseY, MouseButtonInfo(state, lastMouseInput?.modifiers ?: 0)))
    }

    open fun onMouseDragged(x: Double, y: Double, clickedButton: Int, timeSinceLastClick: Long) {
        super.mouseDragged(MouseButtonEvent(x, y, MouseButtonInfo(clickedButton, lastMouseInput?.modifiers ?: 0)), lastDraggedDx, lastDraggedDy)
    }

    open fun onMouseScrolled(mouseX: Double, mouseY: Double, deltaHorizontal: Double, deltaVertical: Double) {
        super.mouseScrolled(mouseX, mouseY, deltaHorizontal, deltaVertical)
    }

    open fun onTick() {
        super.tick()
    }

    open fun onScreenClose() {
        super.onClose()
    }

    open fun onDrawBackground(matrixStack: UMatrixStack, tint: Int) {
        withDrawContext(matrixStack) { drawContext ->
            drawContext.nextStratum()
            val orgProjectionMatrixBuffer = RenderSystem.getProjectionMatrixBuffer()!!
            val orgProjectionType = RenderSystem.getProjectionType()
            //#if MC>=26.4
            //$$super.extractBackground(drawContext)
            //#else
            super.extractBackground(drawContext, lastBackgroundMouseX, lastBackgroundMouseY, lastBackgroundDelta)
            //#endif
            @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
            RenderSystem.setProjectionMatrix(orgProjectionMatrixBuffer, orgProjectionType)
            drawContext.nextStratum()
        }
    }

    companion object {
        @JvmStatic
        val currentScreen: Screen?
            get() = ZRenderLib.getMinecraft().gui.screen()

        @JvmStatic
        fun displayScreen(screen: Screen?) {
            val mc = ZRenderLib.getMinecraft()
            mc.execute {
                mc.gui.setScreen(screen)
            }
        }
    }
}
