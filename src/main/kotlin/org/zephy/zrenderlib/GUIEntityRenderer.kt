package org.zephy.zrenderlib

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.model.HumanoidModel
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.Pose
import net.minecraft.world.item.ItemDisplayContext

object GUIEntityRenderer {
    @JvmStatic
    fun drawPlayer(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        scale: Float = 1f,
        entity: AbstractClientPlayer? = null,
        cacheTag: String? = null,
    ) {
        val playerEntity = entity ?: ZRenderLib.getMinecraft().player ?: return
        val renderState = GUIRenderer.getBaseEntityRenderState<AbstractClientPlayer, AvatarRenderState>(playerEntity)
        val renderStateResult = GUIRenderer.getEntityRenderStateResult(renderState, height * 0.5f * scale, cacheTag = cacheTag)
        renderState.scale = 0.95f
        GUIRenderer.drawEntity(drawContext, renderState, x, y, width, height, renderStateResult)
    }

    fun drawStaticPlayerWithArmor(
        drawContext: GuiGraphicsExtractor,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        scale: Float = 1f,
        wornItems: Map<EquipmentSlot, ItemStack> = emptyMap(),
        cacheTag: String? = null,
    ) {
        val mc = ZRenderLib.getMinecraft()
        val playerEntity = mc.player ?: return
        val renderState = GUIRenderer.getBaseEntityRenderState<AbstractClientPlayer, AvatarRenderState>(playerEntity)
        val renderStateResult = GUIRenderer.getEntityRenderStateResult(renderState, height * 0.5f * scale, cacheTag = cacheTag)
        renderState.walkAnimationSpeed = 0f
        renderState.walkAnimationPos = 0f
        renderState.isAutoSpinAttack = false
        renderState.pose = Pose.STANDING
        renderState.isFallFlying = false
        renderState.isVisuallySwimming = false
        renderState.isCrouching = false
        renderState.swimAmount = 0f
        renderState.ticksUsingItem = 0f
        renderState.isPassenger = false
        renderState.capeFlap = 0f
        renderState.capeLean = 0f
        renderState.capeLean2 = 0f
        renderState.arrowCount = 0
        renderState.shouldApplyFlyingYRot = false
        renderState.chestEquipment = wornItems[EquipmentSlot.CHEST] ?: ItemStack.EMPTY
        renderState.legsEquipment = wornItems[EquipmentSlot.LEGS] ?: ItemStack.EMPTY
        renderState.feetEquipment = wornItems[EquipmentSlot.FEET] ?: ItemStack.EMPTY
        renderState.leftArmPose = HumanoidModel.ArmPose.EMPTY
        renderState.rightArmPose = HumanoidModel.ArmPose.EMPTY
        renderState.leftHandItemState.clear()
        renderState.rightHandItemState.clear()
        renderState.scale = 0.95f

        //#if MC<26.3
        //$$renderState.attackTime = 0f
        //#else
        renderState.swingAnimation = 0f
        //#endif

        renderState.wornHeadType = null
        val headItem = wornItems[EquipmentSlot.HEAD] ?: ItemStack.EMPTY
        val headEquippable = headItem.item.components().get(DataComponents.EQUIPPABLE)
        val hasArmorModel = headEquippable?.assetId()?.isPresent == true
        if (hasArmorModel) {
            renderState.headEquipment = headItem
            renderState.headItem.clear()
        } else if (!headItem.isEmpty) {
            renderState.headEquipment = ItemStack.EMPTY
            mc.itemModelResolver.updateForLiving(
                renderState.headItem,
                headItem,
                ItemDisplayContext.HEAD,
                playerEntity,
            )
        } else {
            renderState.headEquipment = ItemStack.EMPTY
            renderState.headItem.clear()
        }

        GUIRenderer.drawEntity(drawContext, renderState, x, y, width, height, renderStateResult)
    }
}
