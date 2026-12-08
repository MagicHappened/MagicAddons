package org.magic.magicaddons.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.render.pip.GuiEntityRenderer
import net.minecraft.client.renderer.state.gui.GuiRenderState
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState
import net.minecraft.client.renderer.SubmitNodeCollector

class BakedEntityIcon : GuiEntityRenderer(Minecraft.getInstance().entityRenderDispatcher) {

    var isBaked: Boolean = false
        private set

    override fun textureIsReadyToBlit(state: GuiEntityRenderState): Boolean = isBaked

    override fun renderToTexture(
        state: GuiEntityRenderState,
        poseStack: PoseStack,
        collector: SubmitNodeCollector
    ) {
        super.renderToTexture(state, poseStack, collector)
        isBaked = true
    }

    fun submit(state: GuiEntityRenderState, guiState: GuiRenderState) {
        val minecraft = Minecraft.getInstance()

        prepare(state, guiState, minecraft.gameRenderer.featureRenderDispatcher(), minecraft.window.guiScale)
    }
}
