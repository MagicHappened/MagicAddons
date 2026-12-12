package org.magic.magicaddons.util.compat

import net.minecraft.world.phys.Vec3
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.network.chat.Component
import net.minecraft.util.LightCoordsUtil
import net.minecraft.world.phys.shapes.VoxelShape

object RenderCompat {

    private const val OUTLINE_WIDTH: Float = 3f

    fun outline(
        collector: SubmitNodeCollector,
        poseStack: PoseStack,
        shape: VoxelShape,
        color: Int
    ) {
        collector.submitShapeOutline(poseStack, shape, RenderTypes.LINES, color, OUTLINE_WIDTH, false)
    }

    fun submitNameTag(
        collector: SubmitNodeCollector,
        poseStack: PoseStack,
        text: Component,
        camera: CameraRenderState
    ) {
        collector.submitNameTag(poseStack, Vec3.ZERO, 0, text, true, LightCoordsUtil.FULL_BRIGHT, camera)
    }

    class OutlineItem(val offset: Vec3, val shape: VoxelShape, val color: Int)

    fun outlineAll(collector: SubmitNodeCollector, poseStack: PoseStack, items: List<OutlineItem>) {
        items.forEach { item ->
            poseStack.pushPose()
            poseStack.translate(item.offset.x, item.offset.y, item.offset.z)
            collector.submitShapeOutline(poseStack, item.shape, RenderTypes.LINES, item.color, OUTLINE_WIDTH, false)
            poseStack.popPose()
        }
    }

}
